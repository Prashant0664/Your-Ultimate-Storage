package com.project.coordinator_service.Converter;

import com.project.coordinator_service.DTO.FileMapDto;
import com.project.coordinator_service.Entity.FileMap;
import com.project.shared.utils.TransformationEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class FileMapConverter {

  public static FileMapDto toDto(FileMap entity) {
    if (ObjectUtils.isEmpty(entity)) {
      return null;
    }
    return TransformationEngine.convertTo(entity, FileMapDto.class);
  }

  public static FileMap toEntity(FileMapDto dto) {
    if (ObjectUtils.isEmpty(dto)) {
      return null;
    }
    return TransformationEngine.convertTo(dto, FileMap.class);
  }

  public static List<FileMapDto> toDto(List<FileMap> entities) {
    return entities.stream()
        .map(FileMapConverter::toDto)
        .collect(Collectors.toList());
  }

  public static List<FileMap> toEntity(List<FileMapDto> dtos) {
    return dtos.stream()
        .map(FileMapConverter::toEntity)
        .collect(Collectors.toList());
  }
}
