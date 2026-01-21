package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Client.StorageNodeClient;
import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.Hashing.ConsistentHashRouter;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Service.ReshardingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.discovery.event.HeartbeatEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReshardingServiceImpl implements ReshardingService {

  private final ConsistentHashRouter hashRouter;
  private final FileMapRepository mongoRepo;
  private final StorageNodeClient storageClient;
  private final DiscoveryClient discoveryClient;

  private Set<String> knownNodes = new HashSet<>();

  @Override
  @EventListener
  public void onHeartbeat(HeartbeatEvent event) {
    List<String> currentNodes = discoveryClient.getInstances("storage-node-service")
        .stream()
        .map(i -> i.getMetadata().get("nodeId"))
        .filter(Objects::nonNull)
        .toList();

    for (String nodeId : currentNodes) {
      if (!knownNodes.contains(nodeId)) {
        log.info("New Node Detected: {}. Starting re-sharding...", nodeId);
        knownNodes.add(nodeId);
        hashRouter.addNode(nodeId); // Add to Consistent Hash Ring
        triggerBackgroundMigration(nodeId);
      }
    }
  }

  private void triggerBackgroundMigration(String newNodeId) {
    // Scan all file mappings in MongoDB
    mongoRepo.findAll().forEach(fileMap -> {
      boolean fileUpdated = false;

      for (FileMap.ChunkInfo chunk : fileMap.getChunks()) {
        // Ask the Hash Ring: "Which node should theoretically own this?"
        String idealNode = hashRouter.getPrimaryNode(chunk.getChunkId());

        // If the newly joined node is the "Ideal" owner, move the data there
        if (idealNode.equals(newNodeId) && !chunk.getNodeIds().contains(newNodeId)) {
          migrateChunk(fileMap, chunk, newNodeId);
          fileUpdated = true;
        }
      }
      // No need to call save here again, as migrateChunk handles it per-file
    });
  }

  private void migrateChunk(FileMap fileMap, FileMap.ChunkInfo chunk, String targetNodeId) {
    try {
      String sourceNodeId = chunk.getNodeIds().get(0);
      URI sourceUri = getUriForNode(sourceNodeId);
      URI targetUri = getUriForNode(targetNodeId);

      log.info("Migrating chunk {} from {} to {}", chunk.getChunkId(), sourceNodeId, targetNodeId);

      // 2. Fetch the data into the Coordinator (as a relay)
      byte[] chunkData = storageClient.downloadChunk(sourceUri, chunk.getChunkId());

      // 3. Upload to the new Target Node
      storageClient.uploadChunk(
          targetUri,
          chunk.getChunkId(),
          new CustomMultipartFile(chunkData, chunk.getChunkId()),
          chunk.getChunkId()
      );

      // 4. Update the MongoDB metadata
      if (!chunk.getNodeIds().contains(targetNodeId)) {
        chunk.getNodeIds().add(targetNodeId);
        mongoRepo.save(fileMap);
        log.info("Migration successful: Chunk {} now also resides on {}", chunk.getChunkId(), targetNodeId);
      }
    } catch (Exception e) {
      log.error("Migration failed for chunk {} to node {}", chunk.getChunkId(), targetNodeId, e);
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
