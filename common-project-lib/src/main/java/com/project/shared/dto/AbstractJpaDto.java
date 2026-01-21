package com.project.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public abstract class AbstractJpaDto implements Serializable {

  protected LocalDateTime createdAt;
  protected LocalDateTime updatedAt;
  protected String createdBy;
  protected String updatedBy;
  protected Boolean isPublished;
  protected Boolean isDeleted;
}
