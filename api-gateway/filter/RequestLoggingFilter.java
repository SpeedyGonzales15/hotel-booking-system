package com.hotelbooking.apigateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Глобальный фильтр для логирования запросов и ответов
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {
    
    private static final String CORRELATION_ID = "X-Correlation-Id";
    private static final String REQUEST_START_TIME = "requestStartTime";
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Генерация correlation ID если его нет
        String correlationId = request.getHeaders().getFirst(CORRELATION_ID);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = generateCorrelationId();
        }
        
        // Установка времени начала обработки запроса
        exchange.getAttributes().put(REQUEST_START_TIME, Instant.now());
        
        // Добавление correlation ID в заголовки и MDC
        ServerHttpRequest mutatedRequest = request.mutate()
            .header(CORRELATION_ID, correlationId)
            .build();
        
        MDC.put("correlationId", correlationId);
        
        log.info("Incoming request: {} {} from {}", 
            request.getMethod(), 
            request.getURI().getPath(),
            request.getRemoteAddress());
        
        if (log.isDebugEnabled()) {
            log.debug("Request headers: {}", request.getHeaders());
        }
        
        return chain.filter(exchange.mutate().request(mutatedRequest).build())
            .doOnSuccess(v -> logResponse(exchange))
            .doOnError(throwable -> logError(exchange, throwable))
            .doFinally(signalType -> MDC.clear());
    }
    
    private void logResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        Instant startTime = exchange.getAttribute(REQUEST_START_TIME);
        
        if (startTime != null) {
            long duration = Duration.between(startTime, Instant.now()).toMillis();
            log.info("Request completed: {} {} -> {} in {} ms", 
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath(),
                response.getStatusCode(),
                duration);
            
            // Логирование медленных запросов
            if (duration > 1000) {
                log.warn("Slow request detected: {} ms for {} {}", 
                    duration, 
                    exchange.getRequest().getMethod(),
                    exchange.getRequest().getURI().getPath());
            }
        }
    }
    
    private void logError(ServerWebExchange exchange, Throwable throwable) {
        Instant startTime = exchange.getAttribute(REQUEST_START_TIME);
        
        if (startTime != null) {
            long duration = Duration.between(startTime, Instant.now()).toMillis();
            log.error("Request failed: {} {} -> Error: {} in {} ms", 
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath(),
                throwable.getMessage(),
                duration,
                throwable);
        } else {
            log.error("Request failed: {} {} -> Error: {}", 
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath(),
                throwable.getMessage(),
                throwable);
        }
    }
    
    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
    
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}