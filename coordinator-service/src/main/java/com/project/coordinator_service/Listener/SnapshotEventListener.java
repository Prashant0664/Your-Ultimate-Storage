package com.project.coordinator_service.Listener;

import com.project.coordinator_service.Config.RabbitMQConfig;
import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import com.project.shared.dto.SnapshotCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Listens for snapshot (thumbnail) generation events from snapshot-service.
 * Updates FileMetadata with thumbnail information when generation completes.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SnapshotEventListener {

    private final FileMetadataRepository fileMetadataRepository;

    /**
     * Handles SnapshotCreatedEvent from snapshot-service.
     * Updates the file's metadata with the generated thumbnail ID.
     *
     * @param event the snapshot creation event
     */
    @RabbitListener(queues = RabbitMQConfig.SNAPSHOT_EVENTS_QUEUE)
    @Transactional
    public void handleSnapshotCreatedEvent(SnapshotCreatedEvent event) {
        log.info("Received SnapshotCreatedEvent: fileId={}, success={}, thumbnailId={}",
                event.getFileId(), event.isSuccess(), event.getThumbnailId());

        if (!event.isSuccess()) {
            log.warn("Snapshot generation failed for fileId={}: {}",
                    event.getFileId(), event.getErrorMessage());
            return;
        }

        try {
            FileMetadata metadata = fileMetadataRepository.findById(event.getFileId())
                    .orElse(null);

            if (metadata == null) {
                log.warn("FileMetadata not found for fileId={}, cannot update thumbnail",
                        event.getFileId());
                return;
            }

            // Update thumbnail ID
            metadata.setThumbnailId(event.getThumbnailId());
            fileMetadataRepository.save(metadata);

            log.info("Updated FileMetadata with thumbnailId={} for fileId={}",
                    event.getThumbnailId(), event.getFileId());

        } catch (Exception e) {
            log.error("Failed to update FileMetadata with thumbnail for fileId={}: {}",
                    event.getFileId(), e.getMessage(), e);
            // Don't rethrow - we don't want to retry this operation
        }
    }
}
