package com.project.coordinator_service.Entity;

import com.project.shared.entity.AbstractJpaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "file_metadata")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FileMetadata extends AbstractJpaEntity {

  @Id
  private String fileId; // Generated UUID

  private String fileName;
  private Long totalSize;
  private String contentType;
  private String ownerEmail; // Track which user uploaded it

  @Builder.Default
  private boolean isPublic = false; // The visibility flag (default: private)

  @Builder.Default
  private Long viewCount = 0L; // Incremented when user downloads (with permission)

  private String thumbnailId; // ID of the generated thumbnail (null if not yet generated)

  @Enumerated(EnumType.STRING)
  private UploadStatus status; // PENDING, ACTIVE, DELETED

  /**
   * Tags stored as JSON array string, e.g., ["work", "invoice", "2024"].
   * Max 10 tags, each max 20 characters, lowercase.
   */
  @Column(columnDefinition = "JSON")
  private String tags;

  public enum UploadStatus {
    PENDING, ACTIVE, DELETED
  }
}
