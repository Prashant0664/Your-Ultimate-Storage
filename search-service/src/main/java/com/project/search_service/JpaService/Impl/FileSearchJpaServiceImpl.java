package com.project.search_service.JpaService.Impl;

import com.project.search_service.Converter.FileSearchDocumentConverter;
import com.project.search_service.DTO.FileSearchDocumentDto;
import com.project.search_service.Document.FileSearchDocument;
import com.project.search_service.JpaService.FileSearchJpaService;
import com.project.search_service.Repository.FileSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileSearchJpaServiceImpl implements FileSearchJpaService {

  private final FileSearchRepository fileSearchRepository;

  @Override
  public FileSearchDocumentDto save(FileSearchDocumentDto dto) {
    FileSearchDocument entity = FileSearchDocumentConverter.toEntity(dto);
    FileSearchDocument saved = fileSearchRepository.save(entity);
    return FileSearchDocumentConverter.toDto(saved);
  }

  @Override
  public Optional<FileSearchDocumentDto> findByFileId(String fileId) {
    return fileSearchRepository.findById(fileId)
        .map(FileSearchDocumentConverter::toDto);
  }

  @Override
  public List<FileSearchDocumentDto> searchByFileName(String fileName) {
    List<FileSearchDocument> entities = fileSearchRepository.findByFileNameContainingIgnoreCase(fileName);
    return FileSearchDocumentConverter.toDto(entities);
  }

  @Override
  public void delete(String fileId) {
    fileSearchRepository.deleteById(fileId);
  }
}
