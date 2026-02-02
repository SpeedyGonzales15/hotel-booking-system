package com.hotelbooking.eurekaserver.scheduler;

import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Планировщик для периодического обслуживания Eureka Server
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EurekaMaintenanceScheduler {

    private final PeerAwareInstanceRegistry registry;
    
    /**
     * Ежечасная очистка мертвых инстансов (если self-preservation отключен)
     * Выполняется в 0 секунд каждой минуты каждого часа
     */
    @Scheduled(cron = "0 0 * * * *") // Каждый час в 00 минут
    public void hourlyRegistryCleanup() {
        if (!registry.isSelfPreservationModeEnabled()) {
            int evictedCount = registry.evict();
            if (evictedCount > 0) {
                log.info("Hourly cleanup evicted {} dead instances", evictedCount);
            }
        }
    }
    
    /**
     * Ежедневная проверка состояния реестра
     * Выполняется в 3:00 каждое утро
     */
    @Scheduled(cron = "0 0 3 * * *") // Каждый день в 3:00
    public void dailyRegistryAudit() {
        int totalServices = registry.getApplications().getRegisteredApplications()
            .stream()
            .mapToInt(app -> app.getInstances().size())
            .sum();
        
        int upServices = registry.getApplications().getRegisteredApplications()
            .stream()
            .flatMap(app -> app.getInstances().stream())
            .filter(instance -> "UP".equals(instance.getStatus().toString()))
            .mapToInt(instance -> 1)
            .sum();
        
        log.info("Daily registry audit - Total services: {}, Up services: {}, " +
                "Down services: {}", totalServices, upServices, totalServices - upServices);
        
        // Логирование статистики по типам сервисов
        registry.getApplications().getRegisteredApplications()
            .forEach(app -> {
                long upCount = app.getInstances().stream()
                    .filter(instance -> "UP".equals(instance.getStatus().toString()))
                    .count();
                log.debug("Service {}: {}/{} instances up", 
                         app.getName(), upCount, app.getInstances().size());
            });
    }
    
    /**
     * Проверка состояния каждые 5 минут
     */
    @Scheduled(fixedRate = 300000) // 5 минут
    public void healthCheck() {
        boolean selfPreservationEnabled = registry.isSelfPreservationModeEnabled();
        boolean leaseExpirationEnabled = registry.isLeaseExpirationEnabled();
        
        if (selfPreservationEnabled && leaseExpirationEnabled) {
            log.warn("Self-preservation mode is in danger. Consider checking service health.");
        }
    }
}