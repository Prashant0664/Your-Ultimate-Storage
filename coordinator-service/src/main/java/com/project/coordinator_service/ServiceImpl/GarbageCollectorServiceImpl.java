package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Client.StorageNodeClient;
import com.project.coordinator_service.Entity.ChunkRegistry;
import com.project.coordinator_service.Repository.MONGODB.ChunkRegistryRepository;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Service.GarbageCollectorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GarbageCollectorServiceImpl implements GarbageCollectorService {

  private final FileMapRepository mongoRepo;
  private final ChunkRegistryRepository chunkRegistryRepo;
  private final DiscoveryClient discoveryClient;
  private final StorageNodeClient storageClient;

  @Override
  @Scheduled(fixedRate = 1800000) // Run every 30 minutes
  public void performGarbageCollection() {
    log.info("Starting Garbage Collection Cycle...");

    // Strategy 1: Clean orphan chunks from ChunkRegistry (chunks with no file references)
    cleanOrphanChunksFromRegistry();

    // Strategy 2: Clean physical orphans on storage nodes (chunks not in registry)
    cleanPhysicalOrphansOnNodes();

    log.info("Garbage Collection Cycle completed.");
  }

  /**
   * Clean chunks that have no file references in ChunkRegistry.
   * These are safe to delete because no files use them.
   */
  private void cleanOrphanChunksFromRegistry() {
    log.info("Checking for orphan chunks in ChunkRegistry...");
    List<ChunkRegistry> orphanChunks = chunkRegistryRepo.findOrphanChunks();

    for (ChunkRegistry orphan : orphanChunks) {
      log.info("Orphan chunk found: {} (no file references)", orphan.getChunkId());

      // Delete from all storage nodes
      for (String nodeId : orphan.getNodeIds()) {
        try {
          Optional<ServiceInstance> nodeOpt = discoveryClient.getInstances("storage-node-service").stream()
              .filter(inst -> nodeId.equals(inst.getMetadata().get("nodeId")))
              .findFirst();

          if (nodeOpt.isPresent()) {
            storageClient.deleteChunk(nodeOpt.get().getUri(), orphan.getChunkId());
            log.info("Deleted orphan chunk {} from node {}", orphan.getChunkId(), nodeId);
          }
        } catch (Exception e) {
          log.error("Failed to delete chunk {} from node {}", orphan.getChunkId(), nodeId, e);
        }
      }

      // Remove from registry
      chunkRegistryRepo.delete(orphan);
      log.info("Removed orphan chunk {} from registry", orphan.getChunkId());
    }

    log.info("Cleaned {} orphan chunks from registry", orphanChunks.size());
  }

  /**
   * Clean physical chunks on storage nodes that are not in ChunkRegistry.
   * This handles edge cases where uploads failed mid-way.
   */
  private void cleanPhysicalOrphansOnNodes() {
    log.info("Checking for physical orphans on storage nodes...");
    List<ServiceInstance> instances = discoveryClient.getInstances("storage-node-service");

    for (ServiceInstance node : instances) {
      String nodeId = node.getMetadata().get("nodeId");
      URI nodeUri = node.getUri();

      try {
        List<String> physicalChunks = storageClient.listChunks(nodeUri);

        for (String chunkId : physicalChunks) {
          // Check if chunk exists in registry
          boolean existsInRegistry = chunkRegistryRepo.existsById(chunkId);

          if (!existsInRegistry) {
            log.warn("Physical orphan detected: {} on node {} (not in registry). Cleaning up...",
                chunkId, nodeId);
            storageClient.deleteChunk(nodeUri, chunkId);
          }
        }
      } catch (Exception e) {
        log.error("Failed to collect garbage on node {}", nodeId, e);
      }
    }
  }
}
