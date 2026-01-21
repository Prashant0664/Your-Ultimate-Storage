package com.project.search_service.Service;

import com.project.shared.dto.FileUploadEvent;

public interface SearchIndexingService {
  void consumeMessage(FileUploadEvent event);
}
