package com.project.snapshot_service.processor;

import com.project.snapshot_service.dto.SnapshotResult;

import java.io.InputStream;

/**
 * Strategy interface for thumbnail/snapshot processors.
 * Each processor handles a specific type of content (images, PDFs, videos, etc.)
 */
public interface SnapshotProcessor {

    /**
     * Checks if this processor supports the given content type.
     *
     * @param contentType the MIME type of the file
     * @return true if this processor can handle the content type
     */
    boolean supports(String contentType);

    /**
     * Processes the input stream and generates a thumbnail.
     *
     * @param input       the file input stream
     * @param contentType the MIME type of the file
     * @param fileName    the original file name (for extension detection)
     * @return SnapshotResult containing the thumbnail or error information
     */
    SnapshotResult process(InputStream input, String contentType, String fileName);

    /**
     * Gets the default icon for this processor type.
     * Used when processing fails or for unsupported variants.
     *
     * @return byte array containing the default icon image
     */
    byte[] getDefaultIcon();

    /**
     * Gets the processor type identifier.
     *
     * @return the processor type
     */
    SnapshotResult.ProcessorType getProcessorType();

    /**
     * Gets the priority of this processor (higher = checked first).
     * Default is 0.
     *
     * @return priority value
     */
    default int getPriority() {
        return 0;
    }
}
