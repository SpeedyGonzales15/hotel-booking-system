package com.hotelbooking.apigateway.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Фильтр для ограничения частоты запросов (Rate Limiting)
 */
@Slf4j
@Component
public class RateLimitFilter implements WebFilter {
    
    @Value("${gateway.rate-limit.default:100}")
    private int defaultRateLimit;
    
    @Value("${gateway.rate-limit.duration:3600}")
    private int durationSeconds;
    
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String clientIp = getClientIp(exchange);
        String path = exchange.getRequest().getURI().getPath();
        
        // Игнорируем rate limiting для публичных эндпойнтов и health checks
        if (isExcludedFromRateLimit(path)) {
            return chain.filter(exchange);
        }
        
        Bucket bucket = buckets.computeIfAbsent(clientIp, this::createNewBucket);
        
        if (bucket.tryConsume(1)) {
            return chain.filter(exchange);
        } else {
            log.warn("Rate limit exceeded for IP: {} on path: {}", clientIp, path);
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().add("X-Rate-Limit-Retry-After", "60");
            
            return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                    .bufferFactory()
                    .wrap("{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please try again later.\"}".getBytes()))
            );
        }
    }
    
    private Bucket createNewBucket(String clientIp) {
        return Bucket4j.builder()
            .addLimit(Bandwidth.classic(defaultRateLimit, 
                Refill.intervally(defaultRateLimit, Duration.ofSeconds(durationSeconds))))
            .build();
    }
    
    private String getClientIp(ServerWebExchange exchange) {
        String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return exchange.getRequest().getRemoteAddress() != null ? 
               exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : 
               "unknown";
    }
    
    private boolean isExcludedFromRateLimit(String path) {
        return path.startsWith("/actuator") ||
               path.startsWith("/api/bookings/users/register") ||
               path.startsWith("/api/bookings/users/auth") ||
               path.startsWith("/fallback");
    }
}