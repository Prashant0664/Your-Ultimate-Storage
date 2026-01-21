package com.project.snapshot_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "content-types")
public class ContentTypeProperties {

    private List<String> images = new ArrayList<>();
    private List<String> documents = new ArrayList<>();
    private List<String> videos = new ArrayList<>();
    private List<String> skip = new ArrayList<>();
}
