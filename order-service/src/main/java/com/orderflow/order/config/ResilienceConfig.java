package com.orderflow.order.config;

import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;

@Configuration
public class ResilienceConfig {

        /*
     * Only temporary infrastructure/server failures
     * should trigger retry and circuit breaker failure counting.
     */
    private static boolean isTransientFailure(Throwable exception) {

        return exception instanceof ResourceAccessException
                || exception instanceof HttpServerErrorException;
    }

    @Bean
    public Retry userServiceRetry() {

        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(500))
                .retryOnException(ResilienceConfig::isTransientFailure)
                .build();

        return Retry.of("user-service", config);
    }

    @Bean
    public Retry productServiceRetry() {

        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(500))
                .retryOnException(ResilienceConfig::isTransientFailure)
                .build();

        return Retry.of("product-service", config);
    }

    @Bean
    public CircuitBreaker userServiceCircuitBreaker() {

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .permittedNumberOfCallsInHalfOpenState(2)
                .recordException(ResilienceConfig::isTransientFailure)
                .build();

        return CircuitBreaker.of("user-service", config);
    }

    @Bean
    public CircuitBreaker productServiceCircuitBreaker() {

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .permittedNumberOfCallsInHalfOpenState(2)
                .recordException(ResilienceConfig::isTransientFailure)
                .build();

        return CircuitBreaker.of("product-service", config);
    }
}