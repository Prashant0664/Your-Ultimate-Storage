package com.project.snapshot_service.health;

import com.project.snapshot_service.processor.ProcessorRegistry;
import com.project.snapshot_service.processor.SnapshotProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Health indicator for the snapshot service.
 * Checks if all required processors are available.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SnapshotServiceHealthIndicator implements HealthIndicator {

    private final ProcessorRegistry processorRegistry;

    @Override
    public Health health() {
        try {
            List<SnapshotProcessor> processors = processorRegistry.getAllProcessors();

            if (processors.isEmpty()) {
                return Health.down()
                        .withDetail("error", "No processors registered")
                        .build();
            }

            // Check that we have at least the default processor
            boolean hasDefaultProcessor = processors.stream()
                    .anyMatch(p -> p.supports("application/octet-stream"));

            if (!hasDefaultProcessor) {
                return Health.down()
                        .withDetail("error", "Default processor not available")
                        .build();
            }

            // Check image processor
            boolean hasImageProcessor = processors.stream()
                    .anyMatch(p -> p.supports("image/jpeg"));

            // Check PDF processor
            boolean hasPdfProcessor = processors.stream()
                    .anyMatch(p -> p.supports("application/pdf"));

            return Health.up()
                    .withDetail("processors", processors.size())
                    .withDetail("imageProcessor", hasImageProcessor)
                    .withDetail("pdfProcessor", hasPdfProcessor)
                    .withDetail("defaultProcessor", hasDefaultProcessor)
                    .build();

        } catch (Exception e) {
            log.error("Health check failed: {}", e.getMessage(), e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
