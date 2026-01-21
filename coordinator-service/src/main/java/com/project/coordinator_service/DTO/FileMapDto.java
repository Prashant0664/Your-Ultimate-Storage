package com.project.coordinator_service.DTO;

import com.project.coordinator_service.Entity.FileMap;
import com.project.shared.dto.AbstractMongoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FileMapDto extends AbstractMongoDto {

  private String fileId;
  private List<FileMap.ChunkInfo> chunks;
}
