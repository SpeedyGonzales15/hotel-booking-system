package com.hotelbooking.apigateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.InetAddress;

/**
 * API Gateway - единая точка входа для всех запросов к микросервисам.
 * 
 * Основные функции:
 * 1. Маршрутизация запросов к соответствующим сервисам
 * 2. Аутентификация и авторизация через JWT
 * 3. Rate limiting и circuit breaker
 * 4. Логирование и трассировка запросов
 * 5. CORS и безопасность
 */
@Slf4j
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ApiGatewayApplication.class, args);
        
        try {
            String ip = InetAddress.getLocalHost().getHostAddress();
            String port = context.getEnvironment().getProperty("server.port");
            String gatewayUrl = "http://" + ip + ":" + port;
            
            log.info("=========================================");
            log.info("API Gateway Application Started!");
            log.info("Gateway URL: {}", gatewayUrl);
            log.info("Eureka Dashboard: http://localhost:8761");
            log.info("Actuator Health: {}/actuator/health", gatewayUrl);
            log.info("=========================================");
            
        } catch (Exception e) {
            log.error("Error getting host information", e);
        }
    }
}