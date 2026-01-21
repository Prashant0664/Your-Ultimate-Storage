package com.project.coordinator_service.Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ChunkRegistry tracks which files reference each chunk.
 * This enables safe garbage collection - a chunk can only be deleted
 * when no files reference it anymore (referenceCount == 0).
 */
@Document(collection = "chunk_registry")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChunkRegistry {

  @Id
  private String chunkId; // The SHA-256 Hash (same as in FileMap.ChunkInfo)

  @Builder.Default
  private Set<String> referencingFileIds = new HashSet<>(); // Set of fileIds that use this chunk

  private List<String> nodeIds; // Storage nodes holding this chunk

  @Indexed
  private LocalDateTime createdAt;

  private LocalDateTime lastAccessedAt;

  /**
   * Adds a file reference to this chunk.
   */
  public void addReference(String fileId) {
    this.referencingFileIds.add(fileId);
    this.lastAccessedAt = LocalDateTime.now();
  }

  /**
   * Removes a file reference from this chunk.
   */
  public void removeReference(String fileId) {
    this.referencingFileIds.remove(fileId);
  }

  /**
   * Returns the number of files referencing this chunk.
   */
  public int getReferenceCount() {
    return this.referencingFileIds.size();
  }

  /**
   * Returns true if no files reference this chunk (safe to delete).
   */
  public boolean isOrphan() {
    return this.referencingFileIds.isEmpty();
  }
}
