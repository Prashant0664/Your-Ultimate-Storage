package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Client.StorageNodeClient;
import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Service.SelfHealingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SelfHealingServiceImpl implements SelfHealingService {

  private final FileMapRepository mongoRepo;
  private final DiscoveryClient discoveryClient;
  private final StorageNodeClient storageClient;

  private static final int REQUIRED_REPLICAS = 2;

  @Override
  @Scheduled(fixedRate = 60000) // Runs every 6 minutes
  public void performAudit() {
    log.info("Starting Self-Healing Audit...");

    // 1. Get all active node IDs from Eureka
    List<String> activeNodes = discoveryClient.getInstances("storage-node-service")
        .stream()
        .map(i -> i.getMetadata().get("nodeId"))
        .toList();

    // 2. Scan MongoDB for all file maps
    mongoRepo.findAll().forEach(fileMap -> {
      boolean mapChanged = false;

      for (FileMap.ChunkInfo chunk : fileMap.getChunks()) {
        // Find which nodes for this chunk are currently offline
        List<String> liveNodesForChunk = chunk.getNodeIds().stream()
            .filter(activeNodes::contains)
            .toList();

        if (liveNodesForChunk.size() < REQUIRED_REPLICAS && !liveNodesForChunk.isEmpty()) {
          log.warn("Chunk {} is under-replicated! (Found {}/{}). Repairing...",
              chunk.getChunkId(), liveNodesForChunk.size(), REQUIRED_REPLICAS);

          repairChunk(chunk, liveNodesForChunk, activeNodes);
          mapChanged = true;
        }
      }

      if (mapChanged) mongoRepo.save(fileMap);
    });
  }

  private void repairChunk(FileMap.ChunkInfo chunk, List<String> liveNodes, List<String> allActiveNodes) {
    try {
      // 1. Pick a new node that doesn't have the chunk yet
      String newNodeId = allActiveNodes.stream()
          .filter(id -> !chunk.getNodeIds().contains(id))
          .findFirst()
          .orElse(null);

      if (newNodeId == null) return; // No available nodes to replicate to

      // 2. Fetch chunk from a live source node
      URI sourceUri = getUriForNode(liveNodes.get(0));
      byte[] data = storageClient.downloadChunk(sourceUri, chunk.getChunkId());

      // 3. Push to the new target node
      URI targetUri = getUriForNode(newNodeId);
      storageClient.uploadChunk(targetUri, chunk.getChunkId(),
          new CustomMultipartFile(data, chunk.getChunkId()), chunk.getChunkId());

      // 4. Update the node list in the chunk object
      List<String> updatedNodes = new ArrayList<>(liveNodes);
      updatedNodes.add(newNodeId);
      chunk.setNodeIds(updatedNodes);

      log.info("Successfully repaired chunk {} on node {}", chunk.getChunkId(), newNodeId);
    } catch (Exception e) {
      log.error("Failed to repair chunk {}", chunk.getChunkId(), e);
    }
  }

  private URI getUriForNode(String nodeId) {
    return discoveryClient.getInstances("storage-node-service").stream()
        .filter(i -> nodeId.equals(i.getMetadata().get("nodeId")))
        .findFirst()
        .map(ServiceInstance::getUri)
        .orElseThrow();
  }
}
