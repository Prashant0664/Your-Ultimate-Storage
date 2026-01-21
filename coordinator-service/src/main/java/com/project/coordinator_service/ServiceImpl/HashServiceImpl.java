package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Service.HashService;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class HashServiceImpl implements HashService {

  @Override
  public String calculateSHA256(byte[] data) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashBytes = digest.digest(data);
      return HexFormat.of().formatHex(hashBytes);
    } catch (Exception e) {
      throw new RuntimeException("Error calculating SHA-256 hash", e);
    }
  }
}
