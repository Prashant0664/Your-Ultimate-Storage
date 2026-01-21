package com.project.coordinator_service.Client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@FeignClient(name = "storage-node-client", url = "http://placeholder")
public interface StorageNodeClient {

    @PostMapping(value = "/api/v1/storage/chunks/{chunkId}", consumes = "multipart/form-data")
    void uploadChunk(
            URI baseUrl, // This allows us to pass the specific Node's URL dynamically
            @PathVariable("chunkId") String chunkId,
            @RequestPart("file") MultipartFile file,
            @RequestHeader("X-Checksum") String checksum
    );

    @GetMapping(value = "/api/v1/storage/chunks/{chunkId}")
    byte[] downloadChunk(URI baseUrl, @PathVariable("chunkId") String chunkId);
    @GetMapping("/api/v1/storage/chunks")
    List<String> listChunks(URI baseUrl);

    @DeleteMapping("/api/v1/storage/chunks/{chunkId}")
    void deleteChunk(URI baseUrl, @PathVariable("chunkId") String chunkId);

    @GetMapping("/api/v1/storage/chunks/{chunkId}/integrity")
    String getChunkIntegrity(URI baseUrl, @PathVariable("chunkId") String chunkId);
}