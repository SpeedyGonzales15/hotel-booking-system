package com.hotelbooking.apigateway.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Глобальный обработчик исключений для API Gateway
 */
@Slf4j
@Component
@Order(-1)
@RequiredArgsConstructor
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {
    
    private final ObjectMapper objectMapper;
    
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        
        if (response.isCommitted()) {
            return Mono.error(ex);
        }
        
        // Устанавливаем Content-Type
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        ErrorResponse errorResponse = createErrorResponse(ex);
        response.setStatusCode(errorResponse.getStatus());
        
        log.error("Global exception handler caught: {} for path: {}", 
            ex.getMessage(), exchange.getRequest().getURI().getPath(), ex);
        
        try {
            String jsonResponse = objectMapper.writeValueAsString(errorResponse);
            byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Error serializing error response", e);
            return response.writeWith(Mono.empty());
        }
    }
    
    private ErrorResponse createErrorResponse(Throwable ex) {
        if (ex instanceof NotFoundException) {
            return ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND)
                .error("Service Not Found")
                .message("The requested service is unavailable")
                .build();
        }
        
        if (ex instanceof ResponseStatusException responseStatusEx) {
            return ErrorResponse.builder()
                .status(responseStatusEx.getStatusCode())
                .error(responseStatusEx.getReason())
                .message(responseStatusEx.getMessage())
                .build();
        }
        
        if (ex instanceof GatewayException gatewayEx) {
            return ErrorResponse.builder()
                .status(gatewayEx.getStatus())
                .error(gatewayEx.getError())
                .message(gatewayEx.getMessage())
                .build();
        }
        
        // Общая ошибка сервера
        return ErrorResponse.builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .error("Internal Server Error")
            .message("An unexpected error occurred")
            .build();
    }
}