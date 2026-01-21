package com.project.shared.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileUploadEvent implements Serializable {
    private String fileId;
    private String fileName;
    private Long size;
    private String contentType;
    private String uploadTimestamp;
    private String ownerEmail;
    private boolean isPublic;
    private List<String> tags; // Optional tags for the file
}