package com.project.coordinator_service.Controller;

import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import com.project.coordinator_service.Service.ThumbnailService;
import com.project.shared.dto.FileChunkInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Internal API endpoints for service-to-service communication.
 * These endpoints are NOT exposed through the API Gateway.
 * They are accessed directly by internal services via Eureka service discovery.
 */
@RestController
@RequestMapping("/api/v1/internal/files")
@RequiredArgsConstructor
@Slf4j
public class InternalFileController {

    private final FileMetadataRepository metadataRepository;
    private final FileMapRepository fileMapRepository;
    private final DiscoveryClient discoveryClient;
    private final ThumbnailService thumbnailService;

    /**
     * Get chunk locations for a file.
     * Used by snapshot-service to download files for thumbnail generation.
     *
     * @param fileId the file ID
     * @return FileChunkInfo containing chunk locations
     */
    @GetMapping("/{fileId}/chunks")
    public ResponseEntity<FileChunkInfo> getFileChunks(@PathVariable String fileId) {
        log.info("Internal API: Getting chunk info for file {}", fileId);

        // Get file metadata
        FileMetadata metadata = metadataRepository.findById(fileId)
                .orElse(null);

        if (metadata == null) {
            log.warn("File not found: {}", fileId);
            return ResponseEntity.notFound().build();
        }

        if (metadata.getStatus() != FileMetadata.UploadStatus.ACTIVE) {
            log.warn("File {} is not active (status: {})", fileId, metadata.getStatus());
            return ResponseEntity.notFound().build();
        }

        // Get chunk map
        FileMap fileMap = fileMapRepository.findById(fileId)
                .orElse(null);

        if (fileMap == null) {
            log.warn("Chunk map not found for file: {}", fileId);
            return ResponseEntity.notFound().build();
        }

        // Convert to DTO
        List<FileChunkInfo.ChunkLocation> chunks = fileMap.getChunks().stream()
                .map(chunk -> FileChunkInfo.ChunkLocation.builder()
                        .chunkIndex(chunk.getChunkIndex())
                        .chunkId(chunk.getChunkId())
                        .nodeIds(chunk.getNodeIds())
                        .build())
                .collect(Collectors.toList());

        FileChunkInfo response = FileChunkInfo.builder()
                .fileId(fileId)
                .fileName(metadata.getFileName())
                .contentType(metadata.getContentType())
                .totalSize(metadata.getTotalSize())
                .chunks(chunks)
                .build();

        log.info("Returning {} chunks for file {}", chunks.size(), fileId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get storage node URIs by node IDs.
     * Used by snapshot-service to resolve node IDs to actual URIs.
     *
     * @param nodeIds comma-separated list of node IDs
     * @return Map of nodeId to URI
     */
    @GetMapping("/storage-nodes")
    public ResponseEntity<Map<String, String>> getStorageNodeUris(
            @RequestParam("nodeIds") List<String> nodeIds) {
        log.info("Internal API: Resolving URIs for nodes: {}", nodeIds);

        Map<String, String> nodeUriMap = new HashMap<>();
        List<ServiceInstance> storageNodes = discoveryClient.getInstances("storage-node-service");

        for (String nodeId : nodeIds) {
            for (ServiceInstance instance : storageNodes) {
                String instanceNodeId = instance.getMetadata().get("nodeId");
                if (nodeId.equals(instanceNodeId)) {
                    nodeUriMap.put(nodeId, instance.getUri().toString());
                    break;
                }
            }
        }

        log.info("Resolved {} of {} requested nodes", nodeUriMap.size(), nodeIds.size());
        return ResponseEntity.ok(nodeUriMap);
    }

    /**
     * Upload a thumbnail for a file.
     * Used by snapshot-service to store generated thumbnails.
     *
     * @param originalFileId the original file ID
     * @param file           the thumbnail image file
     * @param width          thumbnail width
     * @param height         thumbnail height
     * @param processorType  the processor that generated this thumbnail
     * @return the generated thumbnail ID
     */
    @PostMapping("/thumbnail")
    public ResponseEntity<Map<String, String>> uploadThumbnail(
            @RequestParam("originalFileId") String originalFileId,
            @RequestPart("file") MultipartFile file,
            @RequestParam("width") int width,
            @RequestParam("height") int height,
            @RequestParam(value = "processorType", defaultValue = "DEFAULT") String processorType) {

        log.info("Internal API: Uploading thumbnail for file {} ({}x{}, {} bytes)",
                originalFileId, width, height, file.getSize());

        try {
            byte[] data = file.getBytes();
            String contentType = file.getContentType();
            if (contentType == null) {
                contentType = "image/jpeg";
            }

            String thumbnailId = thumbnailService.storeThumbnail(
                    originalFileId, data, contentType, width, height, processorType);

            String thumbnailUrl = "/api/v1/files/thumbnail/" + originalFileId;

            Map<String, String> response = new HashMap<>();
            response.put("thumbnailId", thumbnailId);
            response.put("thumbnailUrl", thumbnailUrl);

            log.info("Thumbnail uploaded successfully: {} for file {}", thumbnailId, originalFileId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to upload thumbnail for file {}: {}", originalFileId, e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Health check for internal API.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Internal API is healthy");
    }
}
