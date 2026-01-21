package com.project.storage_node_service.Reporter;

import com.netflix.appinfo.ApplicationInfoManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Map;

@Service
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class NodeStatusReporter {

    private final ApplicationInfoManager infoManager;

    @Value("${storage.path}")
    private String storagePath;

    // Runs every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void reportStatus() {
        File disk = new File(storagePath);
        long freeSpace = disk.getFreeSpace(); // bytes
        long totalSpace = disk.getTotalSpace(); // bytes

        // Update Eureka Metadata
        Map<String, String> metadata = infoManager.getInfo().getMetadata();
        metadata.put("freeSpace", String.valueOf(freeSpace));
        metadata.put("totalSpace", String.valueOf(totalSpace));
        metadata.put("usagePercentage", String.valueOf((double)(totalSpace - freeSpace) / totalSpace * 100));

        log.info("Reporting Status to Eureka: Free Space = {} MB", freeSpace / (1024 * 1024));

        // This forces Eureka to refresh the instance info
        infoManager.registerAppMetadata(metadata);
    }
}
