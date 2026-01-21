package com.project.shared.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@SuppressWarnings("serial")
public abstract class AbstractJpaEntity implements Serializable {

  @CreatedDate
  @Column(name = "created_at")
  @Temporal(TemporalType.TIMESTAMP)
  protected LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  @Temporal(TemporalType.TIMESTAMP)
  protected LocalDateTime updatedAt;

  @CreatedBy
  @Column(name = "created_by", nullable = true)
  protected String createdBy;

  @LastModifiedBy
  @Column(name = "updated_by", nullable = true)
  protected String updatedBy;

  @Column(name = "published", columnDefinition = "bit(1) default 1")
  protected Boolean isPublished = true;

  @Column(name = "deleted", columnDefinition = "bit(1) default 0")
  protected Boolean isDeleted = false;

  public Boolean isDeleted() {
    return isDeleted;
  }

  public Boolean isPublished() {
    return isPublished;
  }
}
