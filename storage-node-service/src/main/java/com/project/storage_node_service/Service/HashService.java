package com.project.storage_node_service.Service;

public interface HashService {
  String calculateSHA256(byte[] data) throws Exception;
}
