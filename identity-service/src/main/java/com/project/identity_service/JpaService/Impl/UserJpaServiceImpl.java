package com.project.identity_service.JpaService.Impl;

import com.project.identity_service.Converter.UserConverter;
import com.project.identity_service.DTO.UserDto;
import com.project.identity_service.Entity.User;
import com.project.identity_service.JpaService.UserJpaService;
import com.project.identity_service.Repository.UserRepository;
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
public class UserJpaServiceImpl implements UserJpaService {

  private final UserRepository userRepository;

  @Override
  public UserDto save(UserDto dto) {
    User entity = UserConverter.toEntity(dto);
    User saved = userRepository.save(entity);
    return UserConverter.toDto(saved);
  }

  @Override
  public UserDto saveAndFlush(UserDto dto) {
    User entity = UserConverter.toEntity(dto);
    User saved = userRepository.saveAndFlush(entity);
    return UserConverter.toDto(saved);
  }

  @Override
  public UserDto update(UserDto dto) {
    return save(dto);
  }

  @Override
  public void updateAndDontReturn(UserDto dto) {
    save(dto);
  }

  @Override
  public UserDto updateAndFlush(UserDto dto) {
    return saveAndFlush(dto);
  }

  @Override
  public List<UserDto> save(List<UserDto> dtos) {
    List<User> entities = UserConverter.toEntity(dtos);
    List<User> saved = userRepository.saveAll(entities);
    return UserConverter.toDto(saved);
  }

  @Override
  public void saveAndDontReturn(List<UserDto> dtos) {
    List<User> entities = UserConverter.toEntity(dtos);
    userRepository.saveAll(entities);
  }

  @Override
  public void saveAndDontReturnAndFlush(List<UserDto> dtos) {
    List<User> entities = UserConverter.toEntity(dtos);
    userRepository.saveAllAndFlush(entities);
  }

  @Override
  public List<UserDto> saveAndFlush(List<UserDto> dtos) {
    List<User> entities = UserConverter.toEntity(dtos);
    List<User> saved = userRepository.saveAllAndFlush(entities);
    return UserConverter.toDto(saved);
  }

  @Override
  public List<UserDto> update(List<UserDto> dtos) {
    return save(dtos);
  }

  @Override
  public List<UserDto> updateAndFlush(List<UserDto> dtos) {
    return saveAndFlush(dtos);
  }

  @Override
  public long count() {
    return userRepository.count();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<UserDto> find(Long id) {
    return userRepository.findById(id)
        .map(UserConverter::toDto);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserDto> find(List<Long> ids) {
    List<User> entities = userRepository.findAllById(ids);
    return UserConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserDto> findAll() {
    List<User> entities = userRepository.findAll();
    return UserConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserDto> findAll(Sort sort) {
    List<User> entities = userRepository.findAll(sort);
    return UserConverter.toDto(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<UserDto> findAll(Pageable pageable) {
    return userRepository.findAll(pageable)
        .map(UserConverter::toDto);
  }

  @Override
  public void flush() {
    userRepository.flush();
  }

  @Override
  public void delete(UserDto dto) {
    User entity = UserConverter.toEntity(dto);
    userRepository.delete(entity);
  }

  @Override
  public void delete(List<UserDto> dtos) {
    List<User> entities = UserConverter.toEntity(dtos);
    userRepository.deleteAll(entities);
  }

  @Override
  public void delete(Long id) {
    userRepository.deleteById(id);
  }

  @Override
  public void deleteAll() {
    userRepository.deleteAll();
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserDto> findList(List<Long> ids) {
    return find(ids);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserDto> findAllList() {
    return findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<UserDto> findByEmail(String email) {
    return userRepository.findByEmail(email)
        .map(UserConverter::toDto);
  }

  @Override
  public UserDto saveOrUpdate(UserDto userDto) {
    if (userDto.getId() != null) {
      Optional<User> existing = userRepository.findById(userDto.getId());
      if (existing.isPresent()) {
        return update(userDto);
      }
    }
    return save(userDto);
  }
}
