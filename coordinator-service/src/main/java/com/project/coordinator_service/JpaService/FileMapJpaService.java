package com.project.coordinator_service.JpaService;

import com.project.coordinator_service.DTO.FileMapDto;

import java.util.List;
import java.util.Optional;

public interface FileMapJpaService {

  FileMapDto save(FileMapDto dto);

  Optional<FileMapDto> findByFileId(String fileId);

  List<FileMapDto> findAll();

  void delete(String fileId);

  boolean existsByChunkIdAndNodeId(String chunkId, String nodeId);
}
