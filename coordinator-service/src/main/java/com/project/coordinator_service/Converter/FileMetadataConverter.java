package com.project.coordinator_service.Converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.Entity.FileMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class FileMetadataConverter {

  private static final String THUMBNAIL_URL_PREFIX = "/api/v1/files/thumbnail/";
  private static final ObjectMapper objectMapper = new ObjectMapper();

  public static FileMetadataDto toDto(FileMetadata entity) {
    if (ObjectUtils.isEmpty(entity)) {
      return null;
    }

    // Manual mapping to avoid Orika issues with String -> List<String> for tags field
    FileMetadataDto dto = FileMetadataDto.builder()
        .fileId(entity.getFileId())
        .fileName(entity.getFileName())
        .totalSize(entity.getTotalSize())
        .contentType(entity.getContentType())
        .ownerEmail(entity.getOwnerEmail())
        .isPublic(entity.isPublic())
        .status(entity.getStatus())
        .viewCount(entity.getViewCount())
        .thumbnailId(entity.getThumbnailId())
        .thumbnailUrl(entity.getThumbnailId() != null ? THUMBNAIL_URL_PREFIX + entity.getFileId() : null)
        .tags(parseTags(entity.getTags()))
        .build();

    // Copy audit fields from parent class if available
    dto.setCreatedAt(entity.getCreatedAt());
    dto.setUpdatedAt(entity.getUpdatedAt());

    return dto;
  }

  /**
   * Parse JSON string to List of tags.
   *
   * @param tagsJson JSON array string, e.g., ["work", "invoice"]
   * @return List of tag strings, or empty list if null/invalid
   */
  public static List<String> parseTags(String tagsJson) {
    if (tagsJson == null || tagsJson.isEmpty()) {
      return Collections.emptyList();
    }
    try {
      return objectMapper.readValue(tagsJson, new TypeReference<List<String>>() {});
    } catch (JsonProcessingException e) {
      log.warn("Failed to parse tags JSON: {}", tagsJson, e);
      return Collections.emptyList();
    }
  }

  /**
   * Convert List of tags to JSON string for storage.
   *
   * @param tags List of tag strings
   * @return JSON array string, or null if empty
   */
  public static String tagsToJson(List<String> tags) {
    if (tags == null || tags.isEmpty()) {
      return null;
    }
    try {
      return objectMapper.writeValueAsString(tags);
    } catch (JsonProcessingException e) {
      log.warn("Failed to convert tags to JSON: {}", tags, e);
      return null;
    }
  }

  public static FileMetadata toEntity(FileMetadataDto dto) {
    if (ObjectUtils.isEmpty(dto)) {
      return null;
    }

    // Manual mapping to avoid Orika issues with List<String> -> String for tags field
    FileMetadata entity = FileMetadata.builder()
        .fileId(dto.getFileId())
        .fileName(dto.getFileName())
        .totalSize(dto.getTotalSize())
        .contentType(dto.getContentType())
        .ownerEmail(dto.getOwnerEmail())
        .isPublic(dto.isPublic())
        .status(dto.getStatus())
        .viewCount(dto.getViewCount())
        .thumbnailId(dto.getThumbnailId())
        .tags(tagsToJson(dto.getTags()))
        .build();

    entity.setCreatedAt(dto.getCreatedAt());
    entity.setUpdatedAt(dto.getUpdatedAt());

    return entity;
  }

  public static List<FileMetadataDto> toDto(List<FileMetadata> entities) {
    return entities.stream()
        .map(FileMetadataConverter::toDto)
        .collect(Collectors.toList());
  }

  public static List<FileMetadata> toEntity(List<FileMetadataDto> dtos) {
    return dtos.stream()
        .map(FileMetadataConverter::toEntity)
        .collect(Collectors.toList());
  }
}
