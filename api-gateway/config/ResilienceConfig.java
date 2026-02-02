package com.hotelbooking.apigateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Конфигурация Resilience4j для Circuit Breaker и Time Limiter
 */
@Configuration
public class ResilienceConfig {
    
    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
            .circuitBreakerConfig(circuitBreakerConfig())
            .timeLimiterConfig(timeLimiterConfig())
            .build());
    }
    
    @Bean
    public CircuitBreakerConfig circuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
            .failureRateThreshold(50)                 // Порог ошибок в процентах
            .slowCallRateThreshold(50)                // Порог медленных вызовов
            .slowCallDurationThreshold(Duration.ofSeconds(2)) // Вызов медленный если > 2 сек
            .waitDurationInOpenState(Duration.ofSeconds(30))  // Время в OPEN состоянии
            .permittedNumberOfCallsInHalfOpenState(5) // Количество вызовов в HALF_OPEN
            .minimumNumberOfCalls(10)                 // Минимальное количество вызовов для расчета статистики
            .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
            .slidingWindowSize(100)                   // Размер скользящего окна
            .automaticTransitionFromOpenToHalfOpenEnabled(true)
            .build();
    }
    
    @Bean
    public TimeLimiterConfig timeLimiterConfig() {
        return TimeLimiterConfig.custom()
            .timeoutDuration(Duration.ofSeconds(5))   // Таймаут для вызовов
            .cancelRunningFuture(true)                // Отменять выполняющиеся задачи при таймауте
            .build();
    }
    
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.of(circuitBreakerConfig());
    }
}