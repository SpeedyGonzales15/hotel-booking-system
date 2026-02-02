package com.hotelbooking.bookingservice.config;

import feign.RequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;

@Slf4j
@Configuration
public class FeignConfig {
    
    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Передача заголовков для корреляции запросов
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // Передаем correlation ID
                String correlationId = request.getHeader("X-Correlation-Id");
                if (correlationId != null) {
                    requestTemplate.header("X-Correlation-Id", correlationId);
                }
                
                // Передаем request ID
                String requestId = request.getHeader("X-Request-Id");
                if (requestId != null) {
                    requestTemplate.header("X-Request-Id", requestId);
                }
                
                // Логируем исходящий запрос
                log.debug("Feign request to: {} {}", 
                    requestTemplate.method(), 
                    requestTemplate.url());
            }
        };
    }
}