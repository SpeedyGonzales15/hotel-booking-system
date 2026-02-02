package com.hotelbooking.apigateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Фильтр для добавления correlation ID ко всем исходящим запросам
 */
@Component
public class CorrelationFilter implements GlobalFilter, Ordered {
    
    private static final String CORRELATION_ID = "X-Correlation-Id";
    private static final String REQUEST_ID = "X-Request-Id";
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Получаем или создаем correlation ID
        String correlationId = request.getHeaders().getFirst(CORRELATION_ID);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = generateId();
        }
        
        // Создаем уникальный ID для каждого запроса
        String requestId = generateId();
        
        // Добавляем заголовки к запросу
        ServerHttpRequest mutatedRequest = request.mutate()
            .header(CORRELATION_ID, correlationId)
            .header(REQUEST_ID, requestId)
            .build();
        
        // Добавляем заголовки к ответу
        exchange.getResponse().getHeaders().add(CORRELATION_ID, correlationId);
        exchange.getResponse().getHeaders().add(REQUEST_ID, requestId);
        
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }
    
    private String generateId() {
        return UUID.randomUUID().toString();
    }
    
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}