package com.project.snapshot_service.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Registry for snapshot processors.
 * Manages all available processors and provides lookup by content type.
 */
@Component
@Slf4j
public class ProcessorRegistry {

    private final List<SnapshotProcessor> processors;
    private final DefaultProcessor defaultProcessor;

    /**
     * Constructor with automatic processor injection.
     * Spring will inject all SnapshotProcessor implementations.
     */
    public ProcessorRegistry(List<SnapshotProcessor> processors, DefaultProcessor defaultProcessor) {
        // Sort processors by priority (highest first)
        this.processors = processors.stream()
                .sorted(Comparator.comparingInt(SnapshotProcessor::getPriority).reversed())
                .toList();
        this.defaultProcessor = defaultProcessor;

        log.info("ProcessorRegistry initialized with {} processors:", this.processors.size());
        for (SnapshotProcessor processor : this.processors) {
            log.info("  - {} (priority: {})", processor.getClass().getSimpleName(), processor.getPriority());
        }
    }

    /**
     * Gets the appropriate processor for a content type.
     *
     * @param contentType the MIME type of the file
     * @return the matching processor, or DefaultProcessor if none match
     */
    public SnapshotProcessor getProcessor(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            log.debug("No content type provided, using DefaultProcessor");
            return defaultProcessor;
        }

        // Find the first processor that supports this content type
        // (processors are sorted by priority, so highest priority matches first)
        for (SnapshotProcessor processor : processors) {
            // Skip DefaultProcessor in initial search (it's the fallback)
            if (processor instanceof DefaultProcessor) {
                continue;
            }

            if (processor.supports(contentType)) {
                log.debug("Found processor for '{}': {}", contentType, processor.getClass().getSimpleName());
                return processor;
            }
        }

        log.debug("No specific processor for '{}', using DefaultProcessor", contentType);
        return defaultProcessor;
    }

    /**
     * Gets all registered processors.
     *
     * @return list of all processors
     */
    public List<SnapshotProcessor> getAllProcessors() {
        return processors;
    }

    /**
     * Gets the default processor.
     *
     * @return the DefaultProcessor instance
     */
    public DefaultProcessor getDefaultProcessor() {
        return defaultProcessor;
    }

    /**
     * Checks if a specific content type has a specialized processor.
     *
     * @param contentType the MIME type
     * @return true if a non-default processor handles this type
     */
    public boolean hasSpecializedProcessor(String contentType) {
        SnapshotProcessor processor = getProcessor(contentType);
        return !(processor instanceof DefaultProcessor);
    }
}
