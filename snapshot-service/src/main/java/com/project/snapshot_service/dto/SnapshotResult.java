package com.project.snapshot_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SnapshotResult {
    private byte[] thumbnailData;
    private String contentType;
    private int width;
    private int height;
    private long sizeBytes;
    private boolean success;
    private String errorMessage;
    private ProcessorType processorUsed;

    public enum ProcessorType {
        IMAGE,
        PDF,
        VIDEO,
        DEFAULT
    }

    public static SnapshotResult success(byte[] data, String contentType, int width, int height, ProcessorType processor) {
        return SnapshotResult.builder()
                .thumbnailData(data)
                .contentType(contentType)
                .width(width)
                .height(height)
                .sizeBytes(data != null ? data.length : 0)
                .success(true)
                .processorUsed(processor)
                .build();
    }

    public static SnapshotResult failure(String errorMessage, ProcessorType processor) {
        return SnapshotResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .processorUsed(processor)
                .build();
    }
}
