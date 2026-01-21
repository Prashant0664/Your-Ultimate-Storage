package com.project.coordinator_service.Repository.MONGODB;

import com.project.coordinator_service.Entity.ChunkRegistry;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChunkRegistryRepository extends MongoRepository<ChunkRegistry, String> {

  /**
   * Find all orphan chunks (chunks with no file references).
   * These are safe to delete from storage nodes.
   */
  @Query("{ 'referencingFileIds': { $size: 0 } }")
  List<ChunkRegistry> findOrphanChunks();

  /**
   * Find all chunks referenced by a specific file.
   */
  @Query("{ 'referencingFileIds': ?0 }")
  List<ChunkRegistry> findByReferencingFileId(String fileId);
}
