package com.hotelbooking.eurekaserver.health;

import com.netflix.discovery.shared.Application;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Кастомный health indicator для Eureka Server
 * Проверяет состояние реестра и доступность сервисов
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EurekaServerHealthIndicator implements HealthIndicator {

    private final PeerAwareInstanceRegistry registry;
    
    @Override
    public Health health() {
        try {
            // Получаем список всех зарегистрированных приложений
            List<Application> applications = registry.getApplications().getRegisteredApplications();
            
            int totalServices = applications.stream()
                .mapToInt(app -> app.getInstances().size())
                .sum();
            
            int upServices = applications.stream()
                .flatMap(app -> app.getInstances().stream())
                .filter(instance -> "UP".equals(instance.getStatus().toString()))
                .mapToInt(instance -> 1)
                .sum();
            
            // Проверяем состояние self-preservation mode
            boolean isSelfPreservationEnabled = registry.isSelfPreservationModeEnabled();
            boolean isSelfPreservationInDanger = registry.isLeaseExpirationEnabled();
            
            Health.Builder builder = Health.up()
                .withDetail("totalServices", totalServices)
                .withDetail("upServices", upServices)
                .withDetail("downServices", totalServices - upServices)
                .withDetail("selfPreservationEnabled", isSelfPreservationEnabled)
                .withDetail("selfPreservationInDanger", isSelfPreservationInDanger);
            
            // Если self-preservation mode в опасности, помечаем как WARNING
            if (isSelfPreservationInDanger && isSelfPreservationEnabled) {
                builder = Health.status("WARNING")
                    .withDetail("warning", "Self-preservation mode is in danger. " +
                              "Many services may be down but not evicted.");
            }
            
            // Если нет сервисов, но self-preservation выключен - это нормально
            if (totalServices == 0 && !isSelfPreservationEnabled) {
                builder = Health.up()
                    .withDetail("message", "No services registered yet");
            }
            
            return builder.build();
            
        } catch (Exception e) {
            log.error("Error checking Eureka server health", e);
            return Health.down()
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}