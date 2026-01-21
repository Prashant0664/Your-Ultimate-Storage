package com.project.snapshot_service.service;

import com.project.shared.dto.FileChunkInfo;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.processor.ProcessorRegistry;
import com.project.snapshot_service.processor.SnapshotProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Main service for generating thumbnails/snapshots.
 * Orchestrates file download, processing, and result handling.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SnapshotGenerationService {

    private final FileDownloadService fileDownloadService;
    private final ProcessorRegistry processorRegistry;

    @Value("${snapshot.processing.max-file-size-mb:100}")
    private int maxFileSizeMb;

    /**
     * Generates a thumbnail for the given file.
     *
     * @param fileId      the file ID
     * @param contentType the MIME type of the file
     * @param fileName    the original file name
     * @return SnapshotResult containing the thumbnail or error
     */
    public SnapshotResult generateThumbnail(String fileId, String contentType, String fileName) {
        log.info("Generating thumbnail for file: {} ({})", fileId, contentType);

        try {
            // Get the appropriate processor
            SnapshotProcessor processor = processorRegistry.getProcessor(contentType);
            log.debug("Using processor: {} for content type: {}",
                    processor.getClass().getSimpleName(), contentType);

            // Get file info to check size
            FileChunkInfo fileInfo = fileDownloadService.getFileInfo(fileId);
            if (fileInfo == null) {
                log.error("File not found: {}", fileId);
                return SnapshotResult.failure("File not found: " + fileId, processor.getProcessorType());
            }

            // Download file (full or partial based on size)
            byte[] fileData;
            long maxBytes = (long) maxFileSizeMb * 1024 * 1024;

            if (fileInfo.getTotalSize() > maxBytes) {
                log.info("File {} is large ({} bytes), downloading partial", fileId, fileInfo.getTotalSize());
                fileData = fileDownloadService.downloadPartial(fileId, maxBytes);
            } else {
                log.debug("Downloading full file: {} ({} bytes)", fileId, fileInfo.getTotalSize());
                try (InputStream is = fileDownloadService.downloadFile(fileId)) {
                    fileData = is.readAllBytes();
                }
            }

            if (fileData == null || fileData.length == 0) {
                log.error("Failed to download file: {}", fileId);
                return SnapshotResult.failure("Failed to download file", processor.getProcessorType());
            }

            log.debug("Downloaded {} bytes for file: {}", fileData.length, fileId);

            // Process the file
            InputStream inputStream = new ByteArrayInputStream(fileData);
            SnapshotResult result = processor.process(inputStream, contentType, fileName);

            if (result.isSuccess()) {
                log.info("Successfully generated thumbnail for {}: {}x{}, {} bytes",
                        fileId, result.getWidth(), result.getHeight(), result.getSizeBytes());
            } else {
                log.warn("Thumbnail generation failed for {}: {}", fileId, result.getErrorMessage());
            }

            return result;

        } catch (Exception e) {
            log.error("Error generating thumbnail for file {}: {}", fileId, e.getMessage(), e);
            return SnapshotResult.failure("Thumbnail generation failed: " + e.getMessage(),
                    SnapshotResult.ProcessorType.DEFAULT);
        }
    }

    /**
     * Generates a default icon for the given content type.
     * Used when actual processing is not possible or not needed.
     *
     * @param contentType the MIME type
     * @return SnapshotResult with the default icon
     */
    public SnapshotResult generateDefaultIcon(String contentType) {
        SnapshotProcessor processor = processorRegistry.getProcessor(contentType);
        byte[] iconData = processor.getDefaultIcon();

        if (iconData != null && iconData.length > 0) {
            return SnapshotResult.success(iconData, "image/png", 200, 200, processor.getProcessorType());
        }

        return SnapshotResult.failure("No default icon available", processor.getProcessorType());
    }
}
