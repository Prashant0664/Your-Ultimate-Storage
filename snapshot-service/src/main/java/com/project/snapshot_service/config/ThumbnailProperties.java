package com.project.snapshot_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "snapshot.thumbnail")
public class ThumbnailProperties {

    private int width = 200;
    private int height = 200;
    private double quality = 0.85;
    private String format = "jpeg";
}
