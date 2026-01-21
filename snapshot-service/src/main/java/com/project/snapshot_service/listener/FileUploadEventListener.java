package com.project.snapshot_service.listener;

import com.project.shared.dto.FileUploadEvent;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.service.SnapshotEventPublisher;
import com.project.snapshot_service.service.SnapshotGenerationService;
import com.project.snapshot_service.service.ThumbnailUploadService;
import com.project.snapshot_service.service.ThumbnailUploadService.ThumbnailUploadResult;
import com.project.snapshot_service.util.ContentTypeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class FileUploadEventListener {

    private final ContentTypeUtil contentTypeUtil;
    private final SnapshotEventPublisher eventPublisher;
    private final SnapshotGenerationService snapshotGenerationService;
    private final ThumbnailUploadService thumbnailUploadService;

    @RabbitListener(queues = "${snapshot.queue.name}")
    public void handleFileUploadEvent(FileUploadEvent event) {
        log.info("Received FileUploadEvent: fileId={}, fileName={}, contentType={}, size={}",
                event.getFileId(), event.getFileName(), event.getContentType(), event.getSize());

        try {
            // Check if content type should be skipped entirely
            if (contentTypeUtil.shouldSkip(event.getContentType())) {
                log.info("Skipping file (unsupported type): fileId={}, contentType={}",
                        event.getFileId(), event.getContentType());
                return;
            }

            // Determine processor type for logging
            SnapshotResult.ProcessorType processorType = contentTypeUtil.getProcessorType(event.getContentType());
            log.debug("File categorized as {} - will use {} processor",
                    contentTypeUtil.getCategory(event.getContentType()), processorType);

            // Generate thumbnail
            SnapshotResult result;
            if (contentTypeUtil.isSupported(event.getContentType())) {
                // Generate actual thumbnail
                result = snapshotGenerationService.generateThumbnail(
                        event.getFileId(),
                        event.getContentType(),
                        event.getFileName()
                );
            } else {
                // Use default icon for unsupported types
                log.info("Using default icon for file: fileId={}, contentType={}",
                        event.getFileId(), event.getContentType());
                result = snapshotGenerationService.generateDefaultIcon(event.getContentType());
            }

            // Upload thumbnail to coordinator if generation was successful
            if (result.isSuccess()) {
                ThumbnailUploadResult uploadResult = thumbnailUploadService.uploadThumbnail(
                        event.getFileId(), result);

                if (uploadResult.success()) {
                    // Publish success event with actual thumbnail URL
                    eventPublisher.publishSnapshotCreated(
                            event.getFileId(),
                            uploadResult.thumbnailId(),
                            uploadResult.thumbnailUrl(),
                            result.getWidth(),
                            result.getHeight(),
                            result.getSizeBytes()
                    );

                    log.info("Thumbnail generation and upload completed for file: {} -> {}",
                            event.getFileId(), uploadResult.thumbnailId());
                } else {
                    // Upload failed
                    eventPublisher.publishSnapshotFailed(event.getFileId(),
                            "Thumbnail upload failed: " + uploadResult.errorMessage());
                    log.warn("Thumbnail upload failed for file: {} - {}",
                            event.getFileId(), uploadResult.errorMessage());
                }
            } else {
                eventPublisher.publishSnapshotFailed(event.getFileId(), result.getErrorMessage());
                log.warn("Thumbnail generation failed for file: {} - {}",
                        event.getFileId(), result.getErrorMessage());
            }

        } catch (Exception e) {
            log.error("Failed to process file for thumbnail: fileId={}, error={}",
                    event.getFileId(), e.getMessage(), e);

            eventPublisher.publishSnapshotFailed(event.getFileId(), e.getMessage());

            // Re-throw to trigger DLX retry mechanism
            throw new RuntimeException("Thumbnail generation failed for fileId=" + event.getFileId(), e);
        }
    }
}
