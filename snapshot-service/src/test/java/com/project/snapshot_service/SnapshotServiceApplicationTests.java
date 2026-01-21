package com.project.snapshot_service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for SnapshotServiceApplication.
 * These tests require RabbitMQ and Eureka to be running.
 * Use @Disabled for CI/CD environments without infrastructure.
 */
class SnapshotServiceApplicationTests {

	@Test
	@Disabled("Integration test - requires RabbitMQ and Eureka. Run manually with docker-compose.")
	void contextLoads() {
		// This test would load the full Spring context
		// Enable when running with docker-compose up
	}

}


