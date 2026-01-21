package com.project.coordinator_service.Repository.MONGODB;

import com.project.coordinator_service.Entity.FileMap;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileMapRepository extends MongoRepository<FileMap, String> {
    // MongoDB handles the JSON-like FileMap structure automatically

    @Query(value = "{ 'chunks': { $elemMatch: { 'chunkId': ?0, 'nodeIds': ?1 } } }", exists = true)
    boolean existsByChunkIdAndNodeId(String chunkId, String nodeId);

    /**
     * Find the first FileMap document that contains a chunk with the given chunkId.
     * Used for deduplication - to check if a chunk already exists in the system.
     */
    @Query(value = "{ 'chunks.chunkId': ?0 }")
    Optional<FileMap> findFirstByChunksChunkId(String chunkId);
}