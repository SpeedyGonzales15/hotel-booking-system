package com.hotelbooking.eurekaserver.config;

import com.netflix.appinfo.ApplicationInfoManager;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import com.netflix.eureka.EurekaServerConfig;
import com.netflix.eureka.cluster.PeerEurekaNodes;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.netflix.eureka.server.EurekaServerConfigBean;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceCanceledEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRegisteredEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRenewedEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaRegistryAvailableEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaServerStartedEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * Конфигурация Eureka Server с обработкой событий жизненного цикла сервисов
 */
@Slf4j
@Configuration
public class EurekaServerConfig {

    private static final String LOG_FORMAT = "Eureka Event - {}: {}";
    
    /**
     * Обработчик события регистрации нового сервиса
     */
    @EventListener
    public void onInstanceRegistered(EurekaInstanceRegisteredEvent event) {
        String appName = event.getInstanceInfo().getAppName();
        String instanceId = event.getInstanceInfo().getInstanceId();
        log.info(LOG_FORMAT, "Service Registered", 
                 String.format("App: %s, Instance: %s", appName, instanceId));
        log.debug("Registered service details: {}", event.getInstanceInfo());
    }
    
    /**
     * Обработчик события обновления статуса сервиса (heartbeat)
     */
    @EventListener
    public void onInstanceRenewed(EurekaInstanceRenewedEvent event) {
        String appName = event.getAppName();
        String serverId = event.getServerId();
        log.debug(LOG_FORMAT, "Service Heartbeat", 
                  String.format("App: %s, Instance: %s", appName, serverId));
    }
    
    /**
     * Обработчик события отмены регистрации сервиса
     */
    @EventListener
    public void onInstanceCanceled(EurekaInstanceCanceledEvent event) {
        String appName = event.getAppName();
        String serverId = event.getServerId();
        log.warn(LOG_FORMAT, "Service Unregistered", 
                 String.format("App: %s, Instance: %s", appName, serverId));
    }
    
    /**
     * Обработчик события запуска реестра Eureka
     */
    @EventListener
    public void onRegistryAvailable(EurekaRegistryAvailableEvent event) {
        log.info(LOG_FORMAT, "Registry Available", 
                 "Eureka registry is now available for service registration");
    }
    
    /**
     * Обработчик события полного запуска Eureka Server
     */
    @EventListener
    public void onServerStarted(EurekaServerStartedEvent event) {
        log.info(LOG_FORMAT, "Server Started", 
                 "Eureka Server is fully started and operational");
        log.info("Eureka Dashboard available at: http://localhost:8761");
    }
    
    /**
     * Конфигурация безопасности регистрации (предотвращение self-preservation mode issues)
     */
    @Configuration
    public static class EurekaSecurityConfig {
        
        @Autowired(required = false)
        private PeerAwareInstanceRegistry registry;
        
        /**
         * Метод для ручной очистки мертвых инстансов (для администрирования)
         */
        public void evictDeadInstances() {
            if (registry != null) {
                int evicted = registry.evict();
                log.info("Evicted {} dead instances from registry", evicted);
            }
        }
    }
}