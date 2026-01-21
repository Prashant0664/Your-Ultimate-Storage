package com.project.coordinator_service.Repository.MONGODB;

import com.project.coordinator_service.Entity.ThumbnailMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThumbnailRepository extends MongoRepository<ThumbnailMetadata, String> {

    /**
     * Find thumbnail by original file ID.
     */
    Optional<ThumbnailMetadata> findByOriginalFileId(String originalFileId);

    /**
     * Check if thumbnail exists for a file.
     */
    boolean existsByOriginalFileId(String originalFileId);

    /**
     * Delete thumbnail by original file ID.
     */
    void deleteByOriginalFileId(String originalFileId);
}
