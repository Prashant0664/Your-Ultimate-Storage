package com.project.identity_service.JpaService;

import com.project.identity_service.DTO.UserDto;
import com.project.shared.service.AbstractJpaService;

import java.util.Optional;

public interface UserJpaService extends AbstractJpaService<UserDto, Long> {

  Optional<UserDto> findByEmail(String email);

  UserDto saveOrUpdate(UserDto userDto);
}
