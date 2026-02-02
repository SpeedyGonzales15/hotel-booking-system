package com.hotelbooking.apigateway.filter;

import com.hotelbooking.apigateway.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Фильтр для аутентификации JWT токенов
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {
    
    private final JwtService jwtService;
    private static final String BEARER_PREFIX = "Bearer ";
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        
        // Пропускаем публичные эндпойнты
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }
        
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("No JWT token found for path: {}", path);
            return chain.filter(exchange); // SecurityConfig обработает ошибку
        }
        
        String token = authHeader.substring(BEARER_PREFIX.length());
        
        try {
            if (!jwtService.validateToken(token)) {
                log.warn("Invalid JWT token for path: {}", path);
                return chain.filter(exchange);
            }
            
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);
            Long userId = jwtService.extractUserId(token);
            
            log.debug("Authenticated user: {} with role: {} for path: {}", username, role, path);
            
            // Создаем аутентификацию
            List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + role)
            );
            
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                username, null, authorities
            );
            
            // Создаем SecurityContext
            SecurityContext context = new SecurityContextImpl(authentication);
            
            // Добавляем user info в заголовки для передачи в микросервисы
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id", userId != null ? userId.toString() : "")
                .header("X-User-Name", username)
                .header("X-User-Role", role)
                .build();
            
            ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();
            
            // Устанавливаем аутентификацию в контекст
            return chain.filter(mutatedExchange)
                .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)));
            
        } catch (Exception e) {
            log.error("JWT authentication error: {}", e.getMessage());
            return chain.filter(exchange);
        }
    }
    
    private boolean isPublicEndpoint(String path) {
        return path.startsWith("/api/bookings/users/register") ||
               path.startsWith("/api/bookings/users/auth") ||
               path.startsWith("/api/hotels/hotels") ||
               path.startsWith("/api/hotels/rooms/available") ||
               path.startsWith("/api/hotels/rooms/recommend") ||
               path.startsWith("/actuator") ||
               path.startsWith("/fallback") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/webjars");
    }
}