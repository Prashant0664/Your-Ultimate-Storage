package com.project.coordinator_service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ConfigDebugger {

    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.datasource.url}")
    private String mysqlUrl;

    @PostConstruct
    public void debugConfigs() {
        log.info("======= CONFIGURATION DEBUG =======");
        log.info("Resolved MongoDB URI: {}", mongoUri);
        log.info("Resolved MySQL URL: {}", mysqlUrl);
        log.info("===================================");
        logEnv();
    }
    public void debugConfigs2() {
        log.info("======= CONFIGURATION DEBUG =======");
        log.info("Resolved MongoDB URI: {}", mongoUri);
        log.info("Resolved MySQL URL: {}", mysqlUrl);
        log.info("===================================");
        logEnv();
    }
    public void logEnv() {
        log.info("System Env MONGO_URI: {}", System.getenv("SPRING_DATA_MONGODB_URI"));
    }
}