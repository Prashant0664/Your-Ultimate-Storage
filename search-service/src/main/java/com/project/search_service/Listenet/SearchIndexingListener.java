package com.project.search_service.Listenet;

import com.project.search_service.Config.RabbitMQConfig;
import com.project.search_service.Document.FileSearchDocument;
import com.project.search_service.Repository.FileSearchRepository;
import com.project.shared.dto.FileTagUpdateEvent;
import com.project.shared.dto.FileUploadEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SearchIndexingListener {

    private final FileSearchRepository searchRepository;

    // This must match the queue name defined in your RabbitMQConfig
    @RabbitListener(queues = "search.indexing.queue")
    public void handleFileUpload(FileUploadEvent event) {
        log.info("MQ Message Received: Indexing file '{}' (ID: {})",
                event.getFileName(), event.getFileId());

        try {
            FileSearchDocument doc = FileSearchDocument.builder()
                    .fileId(event.getFileId())
                    .fileName(event.getFileName())
                    .size(event.getSize())
                    .contentType(event.getContentType())
                    .uploadTimestamp(event.getUploadTimestamp())
                    .ownerEmail(event.getOwnerEmail())
                    .isPublic(event.isPublic())
                    .tags(event.getTags())
                    .build();

            searchRepository.save(doc);
            log.info("Successfully indexed in Elasticsearch: {} with tags: {}",
                    event.getFileId(), event.getTags());
        } catch (Exception e) {
            log.error("Failed to index file in Elasticsearch: {}", event.getFileId(), e);
            // In a production app, you might throw an exception here to trigger a retry
        }
    }

    /**
     * Handle tag update events from coordinator-service.
     * Updates the tags field in Elasticsearch for the specified file.
     */
    @RabbitListener(queues = RabbitMQConfig.TAG_UPDATE_QUEUE)
    public void handleTagUpdate(FileTagUpdateEvent event) {
        log.info("MQ Message Received: Tag update for file '{}' with tags: {}",
                event.getFileId(), event.getTags());

        try {
            Optional<FileSearchDocument> existingDoc = searchRepository.findById(event.getFileId());

            if (existingDoc.isPresent()) {
                FileSearchDocument doc = existingDoc.get();
                doc.setTags(event.getTags());
                searchRepository.save(doc);
                log.info("Successfully updated tags in Elasticsearch for file {}: {}",
                        event.getFileId(), event.getTags());
            } else {
                log.warn("File {} not found in Elasticsearch index, cannot update tags", event.getFileId());
            }
        } catch (Exception e) {
            log.error("Failed to update tags in Elasticsearch for file: {}", event.getFileId(), e);
        }
    }
}