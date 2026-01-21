package com.project.coordinator_service.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Tracks which users have liked which files.
 * Each row represents a single like from a user on a file.
 */
@Entity
@Table(name = "file_likes",
    uniqueConstraints = @UniqueConstraint(columnNames = {"fileId", "userEmail"}),
    indexes = {
        @Index(name = "idx_file_likes_file_id", columnList = "fileId"),
        @Index(name = "idx_file_likes_user_email", columnList = "userEmail")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileLike {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String fileId;

  private String userEmail;

  @Builder.Default
  private LocalDateTime likedAt = LocalDateTime.now();
}
