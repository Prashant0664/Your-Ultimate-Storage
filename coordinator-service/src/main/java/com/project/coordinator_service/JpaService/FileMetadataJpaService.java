package com.project.coordinator_service.JpaService;

import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.Entity.FileMetadata;
import com.project.shared.service.AbstractJpaService;

import java.util.List;
import java.util.Optional;

public interface FileMetadataJpaService extends AbstractJpaService<FileMetadataDto, String> {

  Optional<FileMetadataDto> findByFileId(String fileId);

  FileMetadataDto updateStatus(String fileId, FileMetadata.UploadStatus status);

  List<FileMetadataDto> findPublicFiles();

  List<FileMetadataDto> findActivePublicFiles();

  List<FileMetadataDto> findByOwnerEmail(String ownerEmail);

  FileMetadataDto updateVisibility(String fileId, boolean isPublic);
}
