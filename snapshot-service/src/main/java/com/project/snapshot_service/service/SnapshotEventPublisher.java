package com.project.snapshot_service.service;

import com.project.shared.dto.SnapshotCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class SnapshotEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${snapshot.exchange.name}")
    private String exchangeName;

    private static final String SNAPSHOT_CREATED_ROUTING_KEY = "snapshot.created";

    /**
     * Publishes a SnapshotCreatedEvent when thumbnail generation completes successfully.
     *
     * @param fileId       the original file ID
     * @param thumbnailId  the generated thumbnail's file ID
     * @param thumbnailUrl the URL to access the thumbnail
     * @param width        thumbnail width in pixels
     * @param height       thumbnail height in pixels
     * @param sizeBytes    thumbnail size in bytes
     */
    public void publishSnapshotCreated(String fileId, String thumbnailId, String thumbnailUrl,
                                       int width, int height, long sizeBytes) {
        SnapshotCreatedEvent event = SnapshotCreatedEvent.builder()
                .fileId(fileId)
                .thumbnailId(thumbnailId)
                .thumbnailUrl(thumbnailUrl)
                .width(width)
                .height(height)
                .sizeBytes(sizeBytes)
                .generatedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .success(true)
                .build();

        publishEvent(event);
    }

    /**
     * Publishes a SnapshotCreatedEvent when thumbnail generation fails.
     *
     * @param fileId       the original file ID
     * @param errorMessage the error message describing the failure
     */
    public void publishSnapshotFailed(String fileId, String errorMessage) {
        SnapshotCreatedEvent event = SnapshotCreatedEvent.builder()
                .fileId(fileId)
                .generatedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .success(false)
                .errorMessage(errorMessage)
                .build();

        publishEvent(event);
    }

    private void publishEvent(SnapshotCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchangeName, SNAPSHOT_CREATED_ROUTING_KEY, event);

            if (event.isSuccess()) {
                log.info("Published SnapshotCreatedEvent: fileId={}, thumbnailId={}, size={}x{}",
                        event.getFileId(), event.getThumbnailId(), event.getWidth(), event.getHeight());
            } else {
                log.info("Published SnapshotCreatedEvent (failed): fileId={}, error={}",
                        event.getFileId(), event.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("Failed to publish SnapshotCreatedEvent for fileId={}: {}",
                    event.getFileId(), e.getMessage(), e);
        }
    }
}
