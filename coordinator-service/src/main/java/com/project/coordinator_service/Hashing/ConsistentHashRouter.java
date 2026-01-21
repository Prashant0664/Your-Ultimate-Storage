package com.project.coordinator_service.Hashing;

import com.google.common.hash.Hashing;
import org.springframework.stereotype.Service;

import java.util.SortedMap;
import java.util.TreeMap;

@Service
public class ConsistentHashRouter {
    // The Ring: Hash Value -> Node ID
    private final TreeMap<Integer, String> ring = new TreeMap<>();
    private final int numberOfReplicas = 100; // Virtual nodes for even distribution

    public void addNode(String nodeId) {
        for (int i = 0; i < numberOfReplicas; i++) {
            // Hash the ID + index to create virtual nodes
            int hash = hash(nodeId + i);
            ring.put(hash, nodeId);
        }
    }

    public void removeNode(String nodeId) {
        for (int i = 0; i < numberOfReplicas; i++) {
            int hash = hash(nodeId + i);
            ring.remove(hash);
        }
    }

    public String getPrimaryNode(String chunkId) {
        if (ring.isEmpty()) return null;
        int hash = hash(chunkId);
        // Find the first node clockwise
        SortedMap<Integer, String> tailMap = ring.tailMap(hash);
        int key = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        return ring.get(key);
    }

    private int hash(String key) {
        // Use a 32-bit hash like Murmur3 or MD5 for better distribution than hashCode()
        return Math.abs(Hashing.murmur3_32_fixed().hashBytes(key.getBytes()).asInt());
    }
}