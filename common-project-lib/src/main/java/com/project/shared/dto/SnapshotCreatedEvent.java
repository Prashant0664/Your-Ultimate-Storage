package com.project.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SnapshotCreatedEvent implements Serializable {
    private String fileId;
    private String thumbnailId;
    private String thumbnailUrl;
    private int width;
    private int height;
    private long sizeBytes;
    private String generatedAt;
    private boolean success;
    private String errorMessage; // null if success
}
