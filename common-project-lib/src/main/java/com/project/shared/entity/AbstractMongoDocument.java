package com.project.shared.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = {"id"})
@SuppressWarnings("serial")
public abstract class AbstractMongoDocument implements Serializable {

  @CreatedDate
  @Field("created_at")
  protected Date createdAt;

  @LastModifiedDate
  @Field("updated_at")
  protected Date updatedAt;

  @CreatedBy
  @Field("created_by")
  protected String createdBy;

  @LastModifiedBy
  @Field("updated_by")
  protected String updatedBy;

  @Field("published")
  protected Boolean isPublished = true;

  @Field("deleted")
  protected Boolean isDeleted = false;

  public Boolean isDeleted() {
    return isDeleted;
  }

  public Boolean isPublished() {
    return isPublished;
  }
}
