package com.project.coordinator_service.Strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlacementStrategy {
    private final DiscoveryClient discoveryClient;

    public List<ServiceInstance> getBestNodes(int replicationFactor) {
        return discoveryClient.getInstances("storage-node-service")
                .stream()
                // Sort by freeSpace metadata we sent in Step 2!
                .sorted((a, b) -> {
                    long freeA = Long.parseLong(a.getMetadata().getOrDefault("freeSpace", "0"));
                    long freeB = Long.parseLong(b.getMetadata().getOrDefault("freeSpace", "0"));
                    return Long.compare(freeB, freeA); // Descending
                })
                .limit(replicationFactor)
                .toList();
    }
}