package com.project.storage_node_service.ServiceImpl;

import com.project.storage_node_service.Service.HashService;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class HashServiceImpl implements HashService {

  @Override
  public String calculateSHA256(byte[] data) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    byte[] encodedHash = digest.digest(data);
    return HexFormat.of().formatHex(encodedHash);
  }
}
