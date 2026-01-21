package com.project.coordinator_service.Controller;

import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.Entity.ThumbnailMetadata;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import com.project.coordinator_service.Service.ThumbnailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Controller for thumbnail retrieval.
 * Provides endpoints for accessing file thumbnails.
 */
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class ThumbnailController {

    private final ThumbnailService thumbnailService;
    private final FileMetadataRepository fileMetadataRepository;

    /**
     * Get thumbnail for a file.
     * Public files' thumbnails can be accessed without authentication.
     * Private files' thumbnails require the owner's authentication.
     *
     * @param fileId           the file ID
     * @param currentUserEmail the current user's email (from gateway, optional for public files)
     * @return thumbnail image binary
     */
    @GetMapping("/thumbnail/{fileId}")
    public ResponseEntity<byte[]> getThumbnail(
            @PathVariable String fileId,
            @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {

        log.info("Thumbnail request for file: {} by user: {}", fileId, currentUserEmail);

        // Check file exists and get metadata
        Optional<FileMetadata> fileMetadataOpt = fileMetadataRepository.findById(fileId);
        if (fileMetadataOpt.isEmpty()) {
            log.warn("File not found: {}", fileId);
            return ResponseEntity.notFound().build();
        }

        FileMetadata fileMetadata = fileMetadataOpt.get();

        // Check authorization for private files
        if (!fileMetadata.isPublic()) {
            if (currentUserEmail == null || !currentUserEmail.equals(fileMetadata.getOwnerEmail())) {
                log.warn("Unauthorized thumbnail access for private file: {} by user: {}",
                        fileId, currentUserEmail);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        // Get thumbnail
        Optional<ThumbnailMetadata> thumbnailOpt = thumbnailService.getThumbnail(fileId);
        if (thumbnailOpt.isEmpty()) {
            log.info("Thumbnail not found for file: {}", fileId);
            return ResponseEntity.notFound().build();
        }

        ThumbnailMetadata thumbnail = thumbnailOpt.get();

        // Build response with caching headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(thumbnail.getContentType()));
        headers.setContentLength(thumbnail.getSizeBytes());

        // Set cache headers - thumbnails can be cached for 24 hours
        CacheControl cacheControl = CacheControl.maxAge(24, TimeUnit.HOURS)
                .cachePublic();

        return ResponseEntity.ok()
                .headers(headers)
                .cacheControl(cacheControl)
                .eTag(thumbnail.getThumbnailId())
                .body(thumbnail.getData());
    }

    /**
     * Check if a file has a thumbnail.
     *
     * @param fileId the file ID
     * @return true if thumbnail exists
     */
    @GetMapping("/thumbnail/{fileId}/exists")
    public ResponseEntity<Boolean> hasThumbnail(@PathVariable String fileId) {
        boolean exists = thumbnailService.hasThumbnail(fileId);
        return ResponseEntity.ok(exists);
    }
}
