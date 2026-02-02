package com.hotelbooking.bookingservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

import java.net.InetAddress;

/**
 * Booking Service - микросервис для управления бронированиями и пользователями
 * 
 * Основные функции:
 * 1. Управление бронированиями (создание, просмотр, отмена)
 * 2. Управление пользователями (регистрация, аутентификация)
 * 3. Координация саг с Hotel Service
 * 4. Идемпотентность операций
 */
@Slf4j
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaAuditing
@EnableAsync
@OpenAPIDefinition(
    info = @Info(
        title = "Booking Service API",
        version = "1.0",
        description = "API для управления бронированиями отелей"
    )
)
public class BookingServiceApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BookingServiceApplication.class, args);
        
        try {
            String ip = InetAddress.getLocalHost().getHostAddress();
            String port = context.getEnvironment().getProperty("server.port");
            String serviceUrl = "http://" + ip + ":" + port;
            
            log.info("=========================================");
            log.info("Booking Service Application Started!");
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