package com.project.snapshot_service.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration for Resilience4j circuit breaker.
 * Provides fault tolerance for Feign client calls to coordinator and storage nodes.
 */
@Configuration
public class ResilienceConfig {

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        // Open circuit after 50% failure rate
                        .failureRateThreshold(50)
                        // Require at least 5 calls before evaluating failure rate
                        .minimumNumberOfCalls(5)
                        // Time circuit stays open before half-open state
                        .waitDurationInOpenState(Duration.ofSeconds(30))
                        // Number of calls in half-open state
                        .permittedNumberOfCallsInHalfOpenState(3)
                        // Sliding window for counting failures
                        .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                        .slidingWindowSize(10)
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        // Maximum time to wait for a response
                        .timeoutDuration(Duration.ofSeconds(30))
                        .build())
                .build());
    }

    /**
     * Custom configuration for coordinator service calls.
     * Uses more lenient settings since it's a critical path.
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> coordinatorCircuitBreaker() {
        return factory -> factory.configure(builder -> builder
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .failureRateThreshold(60)
                        .minimumNumberOfCalls(10)
                        .waitDurationInOpenState(Duration.ofSeconds(20))
                        .permittedNumberOfCallsInHalfOpenState(5)
                        .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                        .slidingWindowSize(20)
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(60))
                        .build()), "coordinator-service");
    }

    /**
     * Custom configuration for storage node calls.
     * Uses shorter timeouts since storage operations should be fast.
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> storageNodeCircuitBreaker() {
        return factory -> factory.configure(builder -> builder
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .failureRateThreshold(50)
                        .minimumNumberOfCalls(5)
                        .waitDurationInOpenState(Duration.ofSeconds(15))
                        .permittedNumberOfCallsInHalfOpenState(3)
                        .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                        .slidingWindowSize(10)
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(30))
                        .build()), "storage-node-service");
    }
}
