package com.project.snapshot_service.service;

import com.project.snapshot_service.client.CoordinatorClient;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.ByteArrayMultipartFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Service for uploading generated thumbnails to the coordinator.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ThumbnailUploadService {

    private final CoordinatorClient coordinatorClient;

    /**
     * Uploads a thumbnail to the coordinator service.
     *
     * @param fileId the original file ID
     * @param result the snapshot generation result
     * @return ThumbnailUploadResult containing the thumbnail ID and URL
     */
    public ThumbnailUploadResult uploadThumbnail(String fileId, SnapshotResult result) {
        if (!result.isSuccess() || result.getThumbnailData() == null) {
            log.warn("Cannot upload thumbnail for file {}: result is not successful or has no data", fileId);
            return ThumbnailUploadResult.failure("No thumbnail data to upload");
        }

        log.info("Uploading thumbnail for file: {} ({} bytes)", fileId, result.getSizeBytes());

        try {
            // Create MultipartFile from byte array
            String filename = "thumb_" + fileId + "." + getExtension(result.getContentType());
            MultipartFile multipartFile = new ByteArrayMultipartFile(
                    "file",
                    filename,
                    result.getContentType(),
                    result.getThumbnailData()
            );

            // Upload to coordinator
            Map<String, String> response = coordinatorClient.uploadThumbnail(
                    fileId,
                    multipartFile,
                    result.getWidth(),
                    result.getHeight(),
                    result.getProcessorUsed().name()
            );

            String thumbnailId = response.get("thumbnailId");
            String thumbnailUrl = response.get("thumbnailUrl");

            log.info("Thumbnail uploaded successfully: {} -> {}", fileId, thumbnailId);

            return ThumbnailUploadResult.success(thumbnailId, thumbnailUrl);

        } catch (Exception e) {
            log.error("Failed to upload thumbnail for file {}: {}", fileId, e.getMessage(), e);
            return ThumbnailUploadResult.failure("Upload failed: " + e.getMessage());
        }
    }

    /**
     * Gets file extension from content type.
     */
    private String getExtension(String contentType) {
        if (contentType == null) return "jpg";

        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }

    /**
     * Result of thumbnail upload operation.
     */
    public record ThumbnailUploadResult(
            boolean success,
            String thumbnailId,
            String thumbnailUrl,
            String errorMessage
    ) {
        public static ThumbnailUploadResult success(String thumbnailId, String thumbnailUrl) {
            return new ThumbnailUploadResult(true, thumbnailId, thumbnailUrl, null);
        }

        public static ThumbnailUploadResult failure(String errorMessage) {
            return new ThumbnailUploadResult(false, null, null, errorMessage);
        }
    }
}
