package com.project.snapshot_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

/**
 * Feign client for communicating with storage-node-service.
 * Uses dynamic URI to target specific storage nodes.
 */
@FeignClient(name = "storage-node-client", url = "http://placeholder")
public interface StorageNodeClient {

    /**
     * Download a chunk from a specific storage node.
     *
     * @param baseUrl the storage node URI (passed dynamically)
     * @param chunkId the chunk ID (SHA-256 hash)
     * @return chunk bytes
     */
    @GetMapping("/api/v1/storage/chunks/{chunkId}")
    byte[] downloadChunk(URI baseUrl, @PathVariable("chunkId") String chunkId);
}
