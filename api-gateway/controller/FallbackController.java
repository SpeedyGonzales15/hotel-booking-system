package com.hotelbooking.apigateway.controller;

import com.hotelbooking.apigateway.exception.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * Контроллер для обработки fallback маршрутов при недоступности сервисов
 */
@Slf4j
@RestController
@RequestMapping("/fallback")
@RequiredArgsConstructor
public class FallbackController {
    
    @GetMapping("/booking")
    public Mono<ResponseEntity<ErrorResponse>> bookingServiceFallback(ServerWebExchange exchange) {
        log.warn("Booking Service is unavailable, using fallback");
        
        ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .error("Service Unavailable")
            .message("Booking service is temporarily unavailable. Please try again later.")
            .build();
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error));
    }
    
    @GetMapping("/booking-auth")
    public Mono<ResponseEntity<ErrorResponse>> bookingAuthFallback(ServerWebExchange exchange) {
        log.warn("Booking Service authentication is unavailable");
        
        ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .error("Authentication Service Unavailable")
            .message("Authentication service is temporarily unavailable. Please try again later.")
            .build();
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error));
    }
    
    @GetMapping("/hotel-public")
    public Mono<ResponseEntity<ErrorResponse>> hotelPublicFallback(ServerWebExchange exchange) {
        log.warn("Hotel Service (public endpoints) is unavailable");
        
        ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .error("Service Unavailable")
            .message("Hotel information service is temporarily unavailable.")
            .build();
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error));
    }
    
    @GetMapping("/hotel-admin")
    public Mono<ResponseEntity<ErrorResponse>> hotelAdminFallback(ServerWebExchange exchange) {
        log.warn("Hotel Service (admin endpoints) is unavailable");
        
        ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .error("Service Unavailable")
            .message("Hotel management service is temporarily unavailable.")
            .build();
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error));
    }
    
    @GetMapping("/{service}")
    public Mono<ResponseEntity<ErrorResponse>> genericFallback(
            @PathVariable String service, 
            ServerWebExchange exchange) {
        
        log.warn("Service '{}' is unavailable", service);
        
        ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .error("Service Unavailable")
            .message(String.format("%s service is temporarily unavailable.", 
                service.substring(0, 1).toUpperCase() + service.substring(1)))
            .build();
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error));
    }
}