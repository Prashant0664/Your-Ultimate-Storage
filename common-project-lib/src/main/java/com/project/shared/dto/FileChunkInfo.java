package com.project.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * DTO containing chunk information for a file.
 * Used by internal services (like snapshot-service) to download files.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileChunkInfo implements Serializable {

    private String fileId;
    private String fileName;
    private String contentType;
    private Long totalSize;
    private List<ChunkLocation> chunks;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ChunkLocation implements Serializable {
        private int chunkIndex;
        private String chunkId;      // SHA-256 hash
        private List<String> nodeIds; // Storage nodes holding this chunk
    }
}
