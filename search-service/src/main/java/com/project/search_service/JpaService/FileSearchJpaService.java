package com.project.search_service.JpaService;

import com.project.search_service.DTO.FileSearchDocumentDto;

import java.util.List;
import java.util.Optional;

public interface FileSearchJpaService {

  FileSearchDocumentDto save(FileSearchDocumentDto dto);

  Optional<FileSearchDocumentDto> findByFileId(String fileId);

  List<FileSearchDocumentDto> searchByFileName(String fileName);

  void delete(String fileId);
}
