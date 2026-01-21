package com.project.snapshot_service.util;

import com.project.snapshot_service.config.ContentTypeProperties;
import com.project.snapshot_service.dto.SnapshotResult.ProcessorType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ContentTypeUtil {

    private final ContentTypeProperties contentTypeProperties;

    /**
     * Determines the processor type for a given content type.
     *
     * @param contentType the MIME type of the file
     * @return the ProcessorType to use for thumbnail generation
     */
    public ProcessorType getProcessorType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            log.debug("Content type is null or blank, using DEFAULT processor");
            return ProcessorType.DEFAULT;
        }

        String normalizedType = contentType.toLowerCase().trim();

        if (isImage(normalizedType)) {
            return ProcessorType.IMAGE;
        }

        if (isDocument(normalizedType)) {
            return ProcessorType.PDF;
        }

        if (isVideo(normalizedType)) {
            return ProcessorType.VIDEO;
        }

        return ProcessorType.DEFAULT;
    }

    /**
     * Checks if the content type is supported for thumbnail generation.
     *
     * @param contentType the MIME type of the file
     * @return true if thumbnails can be generated, false if should be skipped
     */
    public boolean isSupported(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return false;
        }

        String normalizedType = contentType.toLowerCase().trim();

        // Check if explicitly marked to skip
        if (shouldSkip(normalizedType)) {
            log.debug("Content type '{}' is marked to skip", contentType);
            return false;
        }

        // Check if we have a processor for it
        return isImage(normalizedType) || isDocument(normalizedType) || isVideo(normalizedType);
    }

    /**
     * Checks if this content type should be skipped entirely (no default icon).
     *
     * @param contentType the MIME type of the file
     * @return true if should be skipped
     */
    public boolean shouldSkip(String contentType) {
        if (contentType == null) {
            return true;
        }
        return contentTypeProperties.getSkip().stream()
                .anyMatch(skip -> contentType.toLowerCase().contains(skip.toLowerCase()));
    }

    /**
     * Checks if the content type should use a default icon instead of processing.
     *
     * @param contentType the MIME type of the file
     * @return true if should use default icon
     */
    public boolean shouldUseDefaultIcon(String contentType) {
        return !isSupported(contentType) && !shouldSkip(contentType);
    }

    public boolean isImage(String contentType) {
        if (contentType == null) return false;
        return contentTypeProperties.getImages().stream()
                .anyMatch(type -> contentType.toLowerCase().startsWith(type.toLowerCase()));
    }

    public boolean isDocument(String contentType) {
        if (contentType == null) return false;
        return contentTypeProperties.getDocuments().stream()
                .anyMatch(type -> contentType.toLowerCase().equals(type.toLowerCase()));
    }

    public boolean isVideo(String contentType) {
        if (contentType == null) return false;
        return contentTypeProperties.getVideos().stream()
                .anyMatch(type -> contentType.toLowerCase().startsWith(type.toLowerCase()));
    }

    /**
     * Gets a human-readable category for logging purposes.
     *
     * @param contentType the MIME type
     * @return category name
     */
    public String getCategory(String contentType) {
        ProcessorType type = getProcessorType(contentType);
        return switch (type) {
            case IMAGE -> "Image";
            case PDF -> "Document";
            case VIDEO -> "Video";
            case DEFAULT -> "Other";
        };
    }
}
