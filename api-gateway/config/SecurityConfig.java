package com.hotelbooking.apigateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import reactor.core.publisher.Mono;

/**
 * Конфигурация безопасности для API Gateway
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitFilter rateLimitFilter;
    
    /**
     * Публичные эндпойнты, не требующие аутентификации
     */
    private static final String[] PUBLIC_ENDPOINTS = {
        "/api/bookings/users/register",
        "/api/bookings/users/auth",
        "/api/hotels/hotels",
        "/api/hotels/rooms/available",
        "/api/hotels/rooms/recommend",
        "/actuator/**",
        "/fallback/**",
        "/webjars/**",
        "/v3/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html"
    };
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .cors(cors -> cors.configurationSource(new CorsConfig().corsConfigurationSource()))
            
            .authorizeExchange(exchanges -> exchanges
                // Публичные эндпойнты
                .pathMatchers(PUBLIC_ENDPOINTS).permitAll()
                
                // Эндпойнты только для администраторов
                .pathMatchers(HttpMethod.POST, "/api/hotels/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PUT, "/api/hotels/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/api/hotels/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PATCH, "/api/hotels/**").hasRole("ADMIN")
                
                // Эндпойнты управления пользователями (только ADMIN)
                .pathMatchers(HttpMethod.POST, "/api/bookings/users").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PUT, "/api/bookings/users/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PATCH, "/api/bookings/users/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/api/bookings/users/**").hasRole("ADMIN")
                
                // Все остальные защищенные эндпойнты требуют аутентификации
                .anyExchange().authenticated()
            )
            
            // Добавляем кастомные фильтры
            .addFilterBefore(rateLimitFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .addFilterAt(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            
            // Обработка ошибок аутентификации/авторизации
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint((exchange, ex) -> {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().writeWith(
                        Mono.just(exchange.getResponse()
                            .bufferFactory()
                            .wrap("{\"error\":\"Unauthorized\",\"message\":\"Authentication required\"}".getBytes()))
                    );
                })
                .accessDeniedHandler((exchange, denied) -> {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().writeWith(
                        Mono.just(exchange.getResponse()
                            .bufferFactory()
                            .wrap("{\"error\":\"Forbidden\",\"message\":\"Insufficient permissions\"}".getBytes()))
                    );
                })
            )
            
            .build();
    }
}