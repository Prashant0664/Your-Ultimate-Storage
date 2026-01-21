package com.project.coordinator_service.JpaService.Impl;

import com.project.coordinator_service.Converter.FileMapConverter;
import com.project.coordinator_service.DTO.FileMapDto;
import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.JpaService.FileMapJpaService;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileMapJpaServiceImpl implements FileMapJpaService {

  private final FileMapRepository fileMapRepository;

  @Override
  public FileMapDto save(FileMapDto dto) {
    FileMap entity = FileMapConverter.toEntity(dto);
    FileMap saved = fileMapRepository.save(entity);
    return FileMapConverter.toDto(saved);
  }

  @Override
  public Optional<FileMapDto> findByFileId(String fileId) {
    return fileMapRepository.findById(fileId)
        .map(FileMapConverter::toDto);
  }

  @Override
  public List<FileMapDto> findAll() {
    List<FileMap> entities = fileMapRepository.findAll();
    return FileMapConverter.toDto(entities);
  }

  @Override
  public void delete(String fileId) {
    fileMapRepository.deleteById(fileId);
  }

  @Override
  public boolean existsByChunkIdAndNodeId(String chunkId, String nodeId) {
    return fileMapRepository.existsByChunkIdAndNodeId(chunkId, nodeId);
  }
}
