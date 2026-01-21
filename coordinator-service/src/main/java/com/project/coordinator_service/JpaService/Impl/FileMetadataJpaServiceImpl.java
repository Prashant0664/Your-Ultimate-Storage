package com.project.coordinator_service.JpaService.Impl;

import com.project.coordinator_service.Converter.FileMetadataConverter;
import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.JpaService.FileMetadataJpaService;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class FileMetadataJpaServiceImpl implements FileMetadataJpaService {

  private final FileMetadataRepository fileMetadataRepository;

  @Override
  public FileMetadataDto save(FileMetadataDto dto) {
    FileMetadata entity = FileMetadataConverter.toEntity(dto);
    FileMetadata saved = fileMetadataRepository.save(entity);
    return FileMetadataConverter.toDto(saved);
  }

  @Override
  public FileMetadataDto saveAndFlush(FileMetadataDto dto) {
    FileMetadata entity = FileMetadataConverter.toEntity(dto);
    FileMetadata saved = fileMetadataRepository.saveAndFlush(entity);
    return FileMetadataConverter.toDto(saved);
  }

  @Override
  public FileMetadataDto update(FileMetadataDto dto) {
    return save(dto);
  }

  @Override
  public void updateAndDontReturn(FileMetadataDto dto) {
    save(dto);
  }

  @Override
  public FileMetadataDto updateAndFlush(FileMetadataDto dto) {
    return saveAndFlush(dto);
  }

  @Override
  public List<FileMetadataDto> save(List<FileMetadataDto> dtos) {
    List<FileMetadata> entities = FileMetadataConverter.toEntity(dtos);
    List<FileMetadata> saved = fileMetadataRepository.saveAll(entities);
    return FileMetadataConverter.toDto(saved);
  }

  @Override
  public void saveAndDontReturn(List<FileMetadataDto> dtos) {
    List<FileMetadata> entities = FileMetadataConverter.toEntity(dtos);
    fileMetadataRepository.saveAll(entities);
  }

  @Override
  public void saveAndDontReturnAndFlush(List<FileMetadataDto> dtos) {
    List<FileMetadata> entities = FileMetadataConverter.toEntity(dtos);
    fileMetadataRepository.saveAllAndFlush(entities);
  }

  @Override
  public List<FileMetadataDto> saveAndFlush(List<FileMetadataDto> dtos) {
    List<FileMetadata> entities = FileMetadataConverter.toEntity(dtos);
    List<FileMetadata> saved = fileMetadataRepository.saveAllAndFlush(entities);
    return FileMetadataConverter.toDto(saved);
  }

  @Override
  public List<FileMetadataDto> update(List<FileMetadataDto> dtos) {
    return save(dtos);
  }

  @Override
  public List<FileMetadataDto> updateAndFlush(List<FileMetadataDto> dtos) {
    return saveAndFlush(dtos);
  }

  @Override
  public long count() {
    return fileMetadataRepository.count();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<FileMetadataDto> find(String id) {
    return fileMetadataRepository.findById(id)
        .map(FileMetadataConverter::toDto);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> find(List<String> ids) {
    List<FileMetadata> entities = fileMetadataRepository.findAllById(ids);
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findAll() {
    List<FileMetadata> entities = fileMetadataRepository.findAll();
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findAll(Sort sort) {
    List<FileMetadata> entities = fileMetadataRepository.findAll(sort);
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<FileMetadataDto> findAll(Pageable pageable) {
    return fileMetadataRepository.findAll(pageable)
        .map(FileMetadataConverter::toDto);
  }

  @Override
  public void flush() {
    fileMetadataRepository.flush();
  }

  @Override
  public void delete(FileMetadataDto dto) {
    FileMetadata entity = FileMetadataConverter.toEntity(dto);
    fileMetadataRepository.delete(entity);
  }

  @Override
  public void delete(List<FileMetadataDto> dtos) {
    List<FileMetadata> entities = FileMetadataConverter.toEntity(dtos);
    fileMetadataRepository.deleteAll(entities);
  }

  @Override
  public void delete(String id) {
    fileMetadataRepository.deleteById(id);
  }

  @Override
  public void deleteAll() {
    fileMetadataRepository.deleteAll();
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findList(List<String> ids) {
    return find(ids);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findAllList() {
    return findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<FileMetadataDto> findByFileId(String fileId) {
    return find(fileId);
  }

  @Override
  public FileMetadataDto updateStatus(String fileId, FileMetadata.UploadStatus status) {
    Optional<FileMetadata> optionalEntity = fileMetadataRepository.findById(fileId);
    if (optionalEntity.isPresent()) {
      FileMetadata entity = optionalEntity.get();
      entity.setStatus(status);
      FileMetadata saved = fileMetadataRepository.save(entity);
      return FileMetadataConverter.toDto(saved);
    }
    return null;
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findPublicFiles() {
    List<FileMetadata> entities = fileMetadataRepository.findByIsPublicTrue();
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findActivePublicFiles() {
    List<FileMetadata> entities = fileMetadataRepository.findByIsPublicTrueAndStatus(FileMetadata.UploadStatus.ACTIVE);
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FileMetadataDto> findByOwnerEmail(String ownerEmail) {
    List<FileMetadata> entities = fileMetadataRepository.findByOwnerEmail(ownerEmail);
    return FileMetadataConverter.toDto(entities);
  }

  @Override
  public FileMetadataDto updateVisibility(String fileId, boolean isPublic) {
    Optional<FileMetadata> optionalEntity = fileMetadataRepository.findById(fileId);
    if (optionalEntity.isPresent()) {
      FileMetadata entity = optionalEntity.get();
      entity.setPublic(isPublic);
      FileMetadata saved = fileMetadataRepository.save(entity);
      return FileMetadataConverter.toDto(saved);
    }
    return null;
  }
}
