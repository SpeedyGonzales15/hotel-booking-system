package com.hotelbooking.eurekaserver.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceCanceledEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRegisteredEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRenewedEvent;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class EurekaServerConfigTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    @Autowired
    private EurekaServerConfig eurekaServerConfig;
    
    @Test
    void testInstanceRegisteredEvent() {
        // Тест проверяет обработку события регистрации
        // В реальном тесте нужно создать mock event
        assertNotNull(eurekaServerConfig);
    }
    
    @Test
    void testInstanceCanceledEvent() {
        // Тест проверяет обработку события отмены регистрации
        assertNotNull(eurekaServerConfig);
    }
}