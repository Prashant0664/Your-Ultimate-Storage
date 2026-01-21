package com.project.coordinator_service.Service;

import org.springframework.cloud.client.discovery.event.HeartbeatEvent;

public interface ReshardingService {
  void onHeartbeat(HeartbeatEvent event);
}
