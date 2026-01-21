package com.project.coordinator_service.Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Stores thumbnail metadata and binary data.
 * Stored in MongoDB for efficient binary storage.
 */
@Document(collection = "thumbnails")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThumbnailMetadata {

    @Id
    private String thumbnailId;

    @Indexed
    private String originalFileId; // Reference to the original file

    private byte[] data; // Thumbnail binary data

    private String contentType; // e.g., image/jpeg, image/png

    private int width;

    private int height;

    private long sizeBytes;

    private String processorType; // IMAGE, PDF, VIDEO, DEFAULT

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastAccessedAt;
}
