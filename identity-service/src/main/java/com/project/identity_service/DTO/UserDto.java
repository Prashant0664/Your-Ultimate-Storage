package com.project.identity_service.DTO;

import com.project.shared.dto.AbstractJpaDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserDto extends AbstractJpaDto {

  private Long id;
  private String email;
  private String name;
  private String pictureUrl;
  private String role;
}
