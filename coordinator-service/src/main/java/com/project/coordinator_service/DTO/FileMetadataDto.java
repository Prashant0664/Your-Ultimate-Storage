package com.project.coordinator_service.DTO;

import com.project.coordinator_service.Entity.FileMetadata;
import com.project.shared.dto.AbstractJpaDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FileMetadataDto extends AbstractJpaDto {

  private String fileId;
  private String fileName;
  private Long totalSize;
  private String contentType;
  private String ownerEmail;
  private boolean isPublic;
  private FileMetadata.UploadStatus status;
  private Long viewCount;
  private Long likeCount;
  private Boolean likedByCurrentUser; // Set based on the requesting user
  private String thumbnailId;
  private String thumbnailUrl; // Computed URL: /api/v1/files/thumbnail/{fileId}
  private List<String> tags; // Tags as list for frontend consumption
}
