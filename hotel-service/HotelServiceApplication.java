package com.hotelbooking.hotelservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;

/**
 * Hotel Service - микросервис для управления отелями и номерами
 * 
 * Основные функции:
 * 1. Управление отелями и номерами (CRUD)
 * 2. Проверка доступности номеров
 * 3. Алгоритм планирования занятости (равномерное распределение)
 * 4. Статистика загруженности
 * 5. Идемпотентность операций подтверждения
 */
@Slf4j
@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing
@EnableCaching
@EnableScheduling
@OpenAPIDefinition(
    info = @Info(
        title = "Hotel Service API",
        version = "1.0",
        description = "API для управления отелями и номерами"
    )
)
public class HotelServiceApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(HotelServiceApplication.class, args);
        
        try {
            String ip = InetAddress.getLocalHost().getHostAddress();
            String port = context.getEnvironment().getProperty("server.port");
            String serviceUrl = "http://" + ip + ":" + port;
            
            log.info("=========================================");
            log.info("Hotel Service Application Started!");
            log.info("Service URL: {}", serviceUrl);
            log.info("Eureka Dashboard: http://localhost:8761");
            log.info("API Documentation: {}/swagger-ui.html", serviceUrl);
            log.info("H2 Console: {}/h2-console", serviceUrl);
            log.info("=========================================");
            
        } catch (Exception e) {
            log.error("Error getting host information", e);
        }
    }
}