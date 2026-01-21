package com.project.snapshot_service.client;

import com.project.shared.dto.FileChunkInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Feign client for communicating with coordinator-service.
 * Uses Eureka service discovery to locate the coordinator.
 */
@FeignClient(name = "coordinator-service")
public interface CoordinatorClient {

    /**
     * Get chunk locations for a file.
     *
     * @param fileId the file ID
     * @return FileChunkInfo containing chunk locations and file metadata
     */
    @GetMapping("/api/v1/internal/files/{fileId}/chunks")
    FileChunkInfo getFileChunks(@PathVariable("fileId") String fileId);

    /**
     * Get storage node URIs by node IDs.
     *
     * @param nodeIds list of node IDs to resolve
     * @return Map of nodeId to URI string
     */
    @GetMapping("/api/v1/internal/files/storage-nodes")
    Map<String, String> getStorageNodeUris(@RequestParam("nodeIds") List<String> nodeIds);

    /**
     * Upload a thumbnail for a file.
     *
     * @param originalFileId the original file ID
     * @param file           the thumbnail image file
     * @param width          thumbnail width
     * @param height         thumbnail height
     * @param processorType  the processor that generated this thumbnail
     * @return Map containing thumbnailId and thumbnailUrl
     */
    @PostMapping(value = "/api/v1/internal/files/thumbnail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Map<String, String> uploadThumbnail(
            @RequestParam("originalFileId") String originalFileId,
            @RequestPart("file") MultipartFile file,
            @RequestParam("width") int width,
            @RequestParam("height") int height,
            @RequestParam("processorType") String processorType);
}
