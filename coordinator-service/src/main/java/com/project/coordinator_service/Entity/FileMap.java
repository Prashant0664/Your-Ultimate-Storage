package com.project.coordinator_service.Entity;

import com.project.shared.entity.AbstractMongoDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "file_maps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FileMap extends AbstractMongoDocument {

  @Id
  public String fileId; // Matches the MySQL fileId

  private List<ChunkInfo> chunks;

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class ChunkInfo {
    private int chunkIndex;
    private String chunkId; // The SHA-256 Hash
    private List<String> nodeIds; // List of nodes holding this chunk (Replicas)
  }
}
