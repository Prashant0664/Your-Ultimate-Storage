package com.project.coordinator_service.Service;

import com.project.coordinator_service.Entity.ThumbnailMetadata;

import java.util.Optional;

public interface ThumbnailService {

    /**
     * Stores a thumbnail for a file.
     *
     * @param originalFileId the original file ID
     * @param data           thumbnail binary data
     * @param contentType    MIME type (e.g., image/jpeg)
     * @param width          thumbnail width
     * @param height         thumbnail height
     * @param processorType  the processor that generated this thumbnail
     * @return the generated thumbnail ID
     */
    String storeThumbnail(String originalFileId, byte[] data, String contentType,
                          int width, int height, String processorType);

    /**
     * Retrieves a thumbnail by file ID.
     *
     * @param fileId the original file ID
     * @return Optional containing the thumbnail metadata with data
     */
    Optional<ThumbnailMetadata> getThumbnail(String fileId);

    /**
     * Retrieves a thumbnail by its ID.
     *
     * @param thumbnailId the thumbnail ID
     * @return Optional containing the thumbnail metadata with data
     */
    Optional<ThumbnailMetadata> getThumbnailById(String thumbnailId);

    /**
     * Checks if a thumbnail exists for a file.
     *
     * @param fileId the original file ID
     * @return true if thumbnail exists
     */
    boolean hasThumbnail(String fileId);

    /**
     * Deletes a thumbnail for a file.
     *
     * @param fileId the original file ID
     */
    void deleteThumbnail(String fileId);
}
