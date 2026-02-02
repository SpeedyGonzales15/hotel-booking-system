package com.hotelbooking.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Конфигурация CORS для API Gateway
 */
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsWebFilter corsWebFilter() {
        return new CorsWebFilter(corsConfigurationSource());
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Разрешенные origins
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",  // React development
            "http://localhost:8080",  // Gateway itself
            "http://localhost:4200"   // Angular development
        ));
        
        // Разрешенные методы
        configuration.setAllowedMethods(Arrays.asList(
            HttpMethod.GET.name(),
            HttpMethod.POST.name(),
            HttpMethod.PUT.name(),
            HttpMethod.PATCH.name(),
            HttpMethod.DELETE.name(),
            HttpMethod.OPTIONS.name(),
            HttpMethod.HEAD.name()
        ));
        
        // Разрешенные заголовки
        configuration.setAllowedHeaders(Arrays.asList(
            HttpHeaders.AUTHORIZATION,
            HttpHeaders.CONTENT_TYPE,
            HttpHeaders.ACCEPT,
            HttpHeaders.ORIGIN,
            "X-Requested-With",
            "X-Correlation-Id",
            "X-User-Id",
            "X-User-Role",
            "X-Request-Id"
        ));
        
        // Экспонируемые заголовки
        configuration.setExposedHeaders(Arrays.asList(
            HttpHeaders.CONTENT_DISPOSITION,
            "X-Correlation-Id",
            "X-Request-Id",
            "X-Rate-Limit-Remaining",
            "X-Rate-Limit-Retry-After"
        ));
        
        // Настройки credentials
        configuration.setAllowCredentials(true);
        
        // Максимальное время кэширования preflight запросов
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}