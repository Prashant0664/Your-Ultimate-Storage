package com.project.snapshot_service.service;

import com.project.shared.dto.FileChunkInfo;
import com.project.snapshot_service.client.CoordinatorClient;
import com.project.snapshot_service.client.StorageNodeClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for downloading files from storage nodes.
 * Handles chunk retrieval and assembly for thumbnail processing.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FileDownloadService {

    private final CoordinatorClient coordinatorClient;
    private final StorageNodeClient storageNodeClient;
    private final DiscoveryClient discoveryClient;

    @Value("${snapshot.processing.max-file-size-mb:100}")
    private int maxFileSizeMb;

    /**
     * Downloads a complete file and returns it as an InputStream.
     *
     * @param fileId the file ID to download
     * @return InputStream containing the complete file data
     * @throws RuntimeException if file cannot be downloaded
     */
    public InputStream downloadFile(String fileId) {
        log.info("Downloading file: {}", fileId);

        // Get chunk info from coordinator
        FileChunkInfo chunkInfo = coordinatorClient.getFileChunks(fileId);
        if (chunkInfo == null) {
            throw new RuntimeException("File not found: " + fileId);
        }

        log.info("File {} has {} chunks, total size: {} bytes",
                fileId, chunkInfo.getChunks().size(), chunkInfo.getTotalSize());

        // Check file size limit
        long maxBytes = (long) maxFileSizeMb * 1024 * 1024;
        if (chunkInfo.getTotalSize() > maxBytes) {
            log.warn("File {} exceeds max size ({} > {} bytes), will download partial",
                    fileId, chunkInfo.getTotalSize(), maxBytes);
        }

        // Download all chunks
        byte[] fileData = downloadChunks(chunkInfo);
        return new ByteArrayInputStream(fileData);
    }

    /**
     * Downloads only the first portion of a file (for large files).
     * Useful for extracting thumbnails without downloading the entire file.
     *
     * @param fileId   the file ID to download
     * @param maxBytes maximum bytes to download
     * @return byte array containing partial file data
     * @throws RuntimeException if file cannot be downloaded
     */
    public byte[] downloadPartial(String fileId, long maxBytes) {
        log.info("Downloading partial file: {} (max {} bytes)", fileId, maxBytes);

        // Get chunk info from coordinator
        FileChunkInfo chunkInfo = coordinatorClient.getFileChunks(fileId);
        if (chunkInfo == null) {
            throw new RuntimeException("File not found: " + fileId);
        }

        // If file is smaller than maxBytes, download everything
        if (chunkInfo.getTotalSize() <= maxBytes) {
            return downloadChunks(chunkInfo);
        }

        // Download only enough chunks to reach maxBytes
        return downloadChunksPartial(chunkInfo, maxBytes);
    }

    /**
     * Gets file metadata without downloading the file.
     *
     * @param fileId the file ID
     * @return FileChunkInfo containing metadata
     */
    public FileChunkInfo getFileInfo(String fileId) {
        return coordinatorClient.getFileChunks(fileId);
    }

    /**
     * Downloads all chunks and assembles them into a complete file.
     */
    private byte[] downloadChunks(FileChunkInfo chunkInfo) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Sort chunks by index to ensure correct order
        List<FileChunkInfo.ChunkLocation> sortedChunks = chunkInfo.getChunks().stream()
                .sorted(Comparator.comparingInt(FileChunkInfo.ChunkLocation::getChunkIndex))
                .collect(Collectors.toList());

        for (FileChunkInfo.ChunkLocation chunk : sortedChunks) {
            byte[] chunkData = downloadChunk(chunk);
            try {
                outputStream.write(chunkData);
            } catch (Exception e) {
                throw new RuntimeException("Failed to assemble file: " + chunkInfo.getFileId(), e);
            }
        }

        log.info("Downloaded complete file: {} ({} bytes from {} chunks)",
                chunkInfo.getFileId(), outputStream.size(), sortedChunks.size());

        return outputStream.toByteArray();
    }

    /**
     * Downloads chunks until maxBytes is reached.
     */
    private byte[] downloadChunksPartial(FileChunkInfo chunkInfo, long maxBytes) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        long bytesDownloaded = 0;

        // Sort chunks by index
        List<FileChunkInfo.ChunkLocation> sortedChunks = chunkInfo.getChunks().stream()
                .sorted(Comparator.comparingInt(FileChunkInfo.ChunkLocation::getChunkIndex))
                .collect(Collectors.toList());

        for (FileChunkInfo.ChunkLocation chunk : sortedChunks) {
            if (bytesDownloaded >= maxBytes) {
                break;
            }

            byte[] chunkData = downloadChunk(chunk);
            try {
                outputStream.write(chunkData);
                bytesDownloaded += chunkData.length;
            } catch (Exception e) {
                throw new RuntimeException("Failed to assemble file: " + chunkInfo.getFileId(), e);
            }
        }

        log.info("Downloaded partial file: {} ({} bytes from first chunks)",
                chunkInfo.getFileId(), outputStream.size());

        return outputStream.toByteArray();
    }

    /**
     * Downloads a single chunk, trying multiple replica nodes if needed.
     */
    private byte[] downloadChunk(FileChunkInfo.ChunkLocation chunk) {
        Exception lastException = null;

        for (String nodeId : chunk.getNodeIds()) {
            try {
                URI nodeUri = resolveNodeUri(nodeId);
                if (nodeUri == null) {
                    log.warn("Could not resolve URI for node: {}", nodeId);
                    continue;
                }

                log.debug("Downloading chunk {} from node {}", chunk.getChunkId(), nodeId);
                byte[] data = storageNodeClient.downloadChunk(nodeUri, chunk.getChunkId());

                if (data != null && data.length > 0) {
                    return data;
                }
            } catch (FeignException e) {
                log.warn("Failed to download chunk {} from node {}: {}",
                        chunk.getChunkId(), nodeId, e.getMessage());
                lastException = e;
            } catch (Exception e) {
                log.warn("Error downloading chunk {} from node {}: {}",
                        chunk.getChunkId(), nodeId, e.getMessage());
                lastException = e;
            }
        }

        throw new RuntimeException("Failed to download chunk " + chunk.getChunkId() +
                " from any replica node", lastException);
    }

    /**
     * Resolves a node ID to its URI using Eureka discovery.
     */
    private URI resolveNodeUri(String nodeId) {
        List<ServiceInstance> instances = discoveryClient.getInstances("storage-node-service");

        for (ServiceInstance instance : instances) {
            String instanceNodeId = instance.getMetadata().get("nodeId");
            if (nodeId.equals(instanceNodeId)) {
                return instance.getUri();
            }
        }

        log.warn("No storage node found with nodeId: {}", nodeId);
        return null;
    }
}
