package com.project.search_service.DTO;

import com.project.shared.dto.AbstractElasticsearchDto;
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
public class FileSearchDocumentDto extends AbstractElasticsearchDto {

  private String fileId;
  private String fileName;
  private Long size;
  private String contentType;
  private String uploadTimestamp;
  private String ownerEmail;
  private boolean isPublic;
}
