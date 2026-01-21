package com.project.search_service.ServiceImpl;

import com.project.search_service.Document.FileSearchDocument;
import com.project.search_service.Repository.FileSearchRepository;
import com.project.search_service.Service.SearchIndexingService;
import com.project.shared.dto.FileUploadEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SearchIndexingServiceImpl implements SearchIndexingService {

  private final FileSearchRepository repository;

  @Override
  @RabbitListener(queues = "search.indexing.queue")
  public void consumeMessage(FileUploadEvent event) {
    log.info("Received message for indexing: {}", event.getFileName());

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

    repository.save(doc);
    log.info("File {} indexed in Elasticsearch with tags: {}", event.getFileName(), event.getTags());
  }
}
