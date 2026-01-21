package com.project.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public abstract class AbstractElasticsearchDto implements Serializable {

  protected Date createdAt;
  protected Date updatedAt;
  protected String createdBy;
  protected String updatedBy;
  protected Boolean isPublished;
  protected Boolean isDeleted;
}
