package com.project.search_service.Converter;

import com.project.search_service.DTO.FileSearchDocumentDto;
import com.project.search_service.Document.FileSearchDocument;
import com.project.shared.utils.TransformationEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class FileSearchDocumentConverter {

  public static FileSearchDocumentDto toDto(FileSearchDocument entity) {
    if (ObjectUtils.isEmpty(entity)) {
      return null;
    }
    return TransformationEngine.convertTo(entity, FileSearchDocumentDto.class);
  }

  public static FileSearchDocument toEntity(FileSearchDocumentDto dto) {
    if (ObjectUtils.isEmpty(dto)) {
      return null;
    }
    return TransformationEngine.convertTo(dto, FileSearchDocument.class);
  }

  public static List<FileSearchDocumentDto> toDto(List<FileSearchDocument> entities) {
    return entities.stream()
        .map(FileSearchDocumentConverter::toDto)
        .collect(Collectors.toList());
  }

  public static List<FileSearchDocument> toEntity(List<FileSearchDocumentDto> dtos) {
    return dtos.stream()
        .map(FileSearchDocumentConverter::toEntity)
        .collect(Collectors.toList());
  }
}
