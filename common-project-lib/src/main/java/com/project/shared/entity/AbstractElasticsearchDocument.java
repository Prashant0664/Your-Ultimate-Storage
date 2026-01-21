package com.project.shared.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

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
public abstract class AbstractElasticsearchDocument implements Serializable {

  @Field(type = FieldType.Date, format = DateFormat.date_time)
  protected Date createdAt;

  @Field(type = FieldType.Date, format = DateFormat.date_time)
  protected Date updatedAt;

  @Field(type = FieldType.Keyword)
  protected String createdBy;

  @Field(type = FieldType.Keyword)
  protected String updatedBy;

  @Field(type = FieldType.Boolean)
  protected Boolean isPublished = true;

  @Field(type = FieldType.Boolean)
  protected Boolean isDeleted = false;

  public Boolean isDeleted() {
    return isDeleted;
  }

  public Boolean isPublished() {
    return isPublished;
  }
}
