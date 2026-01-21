package com.project.identity_service.Converter;

import com.project.identity_service.DTO.UserDto;
import com.project.identity_service.Entity.User;
import com.project.shared.utils.TransformationEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class UserConverter {

  public static UserDto toDto(User entity) {
    if (ObjectUtils.isEmpty(entity)) {
      return null;
    }
    return TransformationEngine.convertTo(entity, UserDto.class);
  }

  public static User toEntity(UserDto dto) {
    if (ObjectUtils.isEmpty(dto)) {
      return null;
    }
    return TransformationEngine.convertTo(dto, User.class);
  }

  public static List<UserDto> toDto(List<User> entities) {
    return entities.stream()
        .map(UserConverter::toDto)
        .collect(Collectors.toList());
  }

  public static List<User> toEntity(List<UserDto> dtos) {
    return dtos.stream()
        .map(UserConverter::toEntity)
        .collect(Collectors.toList());
  }
}
