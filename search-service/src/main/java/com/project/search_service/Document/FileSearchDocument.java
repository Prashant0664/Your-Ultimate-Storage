package com.project.search_service.Document;

import com.project.shared.entity.AbstractElasticsearchDocument;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Document(indexName = "files")
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class FileSearchDocument extends AbstractElasticsearchDocument {

  @Id
  private String fileId;

  @Field(type = FieldType.Text, analyzer = "standard")
  private String fileName;

  @Field(type = FieldType.Long)
  private Long size;

  @Field(type = FieldType.Keyword)
  private String contentType;

  @Field(type = FieldType.Date, format = {}, pattern = "uuuu-MM-dd'T'HH:mm:ss.SSSSSS")
  private String uploadTimestamp;

  @Field(type = FieldType.Keyword)
  private String ownerEmail;

  @Field(type = FieldType.Boolean)
  private boolean isPublic;

  /**
   * Tags for the file. Using Keyword type for exact matching.
   * Supports multi-value field for tag-based filtering.
   */
  @Field(type = FieldType.Keyword)
  private List<String> tags;
}
