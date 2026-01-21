package com.project.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Event published when file tags are updated.
 * Used to sync tags to the search service (Elasticsearch).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileTagUpdateEvent implements Serializable {
    private String fileId;
    private List<String> tags;
}
