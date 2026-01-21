package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Client.StorageNodeClient;
import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Service.DataScrubbingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataScrubbingServiceImpl implements DataScrubbingService {

  private final FileMapRepository mongoRepo;
  private final DiscoveryClient discoveryClient;
  private final StorageNodeClient storageClient;

  @Override
  @Scheduled(fixedRate = 86400000) // Run every 24 hours (Scrubbing is resource-intensive)
  public void performScrubbing() {
    log.info("Starting Bit-Rot Scrubbing Cycle...");

    List<FileMap> allFileMaps = mongoRepo.findAll();

    for (FileMap fileMap : allFileMaps) {
      for (FileMap.ChunkInfo chunk : fileMap.getChunks()) {
        String originalHash = chunk.getChunkId(); // The ID is the original hash

        for (String nodeId : chunk.getNodeIds()) {
          try {
            URI nodeUri = getUriForNode(nodeId);

            // 1. Ask node for the ACTUAL current hash of the file
            String currentPhysicalHash = storageClient.getChunkIntegrity(nodeUri, originalHash);

            // 2. Compare
            if (!originalHash.equalsIgnoreCase(currentPhysicalHash)) {
              log.error("BIT ROT DETECTED! Chunk {} on node {} is corrupted.", originalHash, nodeId);

              // 3. Handle Corruption
              handleCorruption(fileMap, chunk, nodeId, nodeUri);
            }
          } catch (Exception e) {
            log.warn("Could not check integrity for chunk {} on node {}", originalHash, nodeId);
          }
        }
      }
    }
  }

  private void handleCorruption(FileMap fileMap, FileMap.ChunkInfo chunk, String corruptNodeId, URI corruptNodeUri) {
    // A. Delete the corrupted file
    storageClient.deleteChunk(corruptNodeUri, chunk.getChunkId());

    // B. Remove the corrupt node from the MongoDB list
    chunk.getNodeIds().remove(corruptNodeId);
    mongoRepo.save(fileMap);

    // C. Trigger repair (The SelfHealingService will see 1/2 replicas and fix it)
    log.info("Corrupt chunk removed. Self-healing will replicate a healthy copy shortly.");
  }

  private URI getUriForNode(String nodeId) {
    return discoveryClient.getInstances("storage-node-service").stream()
        .filter(i -> nodeId.equals(i.getMetadata().get("nodeId")))
        .findFirst()
        .map(ServiceInstance::getUri)
        .orElseThrow();
  }
}
