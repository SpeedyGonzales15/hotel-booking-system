package com.hotelbooking.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

/**
 * Конфигурация маршрутов API Gateway
 */
@Configuration
public class GatewayConfig {
    
    /**
     * Определение маршрутов для всех сервисов
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            
            // ========== BOOKING SERVICE ==========
            .route("booking-service-auth", r -> r
                .path("/api/bookings/users/register", "/api/bookings/users/auth")
                .and()
                .method(HttpMethod.POST)
                .filters(f -> f
                    .rewritePath("/api/bookings/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "booking-auth")
                    .circuitBreaker(config -> config
                        .setName("bookingAuthCircuitBreaker")
                        .setFallbackUri("forward:/fallback/booking-auth")))
                .uri("lb://BOOKING-SERVICE"))
            
            .route("booking-service-public", r -> r
                .path("/api/bookings/actuator/**")
                .filters(f -> f
                    .rewritePath("/api/bookings/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "booking-public"))
                .uri("lb://BOOKING-SERVICE"))
            
            .route("booking-service-secure", r -> r
                .path("/api/bookings/**")
                .and()
                .predicate(p -> {
                    // Проверяем, что путь не является публичным
                    String path = p.getRequest().getURI().getPath();
                    return !path.equals("/api/bookings/users/register") &&
                           !path.equals("/api/bookings/users/auth") &&
                           !path.startsWith("/api/bookings/actuator");
                })
                .filters(f -> f
                    .rewritePath("/api/bookings/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "booking-secure")
                    .circuitBreaker(config -> config
                        .setName("bookingCircuitBreaker")
                        .setFallbackUri("forward:/fallback/booking"))
                    .retry(config -> config
                        .setRetries(2)
                        .setMethods(HttpMethod.GET, HttpMethod.POST)
                        .setSeries(5, 5)))
                .uri("lb://BOOKING-SERVICE"))
            
            // ========== HOTEL SERVICE ==========
            .route("hotel-service-public", r -> r
                .path("/api/hotels/hotels", "/api/hotels/rooms/available", 
                      "/api/hotels/rooms/recommend")
                .and()
                .method(HttpMethod.GET)
                .filters(f -> f
                    .rewritePath("/api/hotels/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "hotel-public")
                    .circuitBreaker(config -> config
                        .setName("hotelPublicCircuitBreaker")
                        .setFallbackUri("forward:/fallback/hotel-public")))
                .uri("lb://HOTEL-SERVICE"))
            
            .route("hotel-service-actuator", r -> r
                .path("/api/hotels/actuator/**")
                .filters(f -> f
                    .rewritePath("/api/hotels/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "hotel-actuator"))
                .uri("lb://HOTEL-SERVICE"))
            
            .route("hotel-service-admin", r -> r
                .path("/api/hotels/**")
                .and()
                .predicate(p -> {
                    // Административные эндпойнты требуют роли ADMIN
                    String path = p.getRequest().getURI().getPath();
                    return !path.equals("/api/hotels/hotels") &&
                           !path.equals("/api/hotels/rooms/available") &&
                           !path.equals("/api/hotels/rooms/recommend") &&
                           !path.startsWith("/api/hotels/actuator");
                })
                .filters(f -> f
                    .rewritePath("/api/hotels/(?<segment>.*)", "/${segment}")
                    .addRequestHeader("X-Gateway-Route", "hotel-admin")
                    .circuitBreaker(config -> config
                        .setName("hotelAdminCircuitBreaker")
                        .setFallbackUri("forward:/fallback/hotel-admin"))
                    .retry(config -> config
                        .setRetries(1)
                        .setMethods(HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)))
                .uri("lb://HOTEL-SERVICE"))
            
            // ========== FALLBACK ROUTES ==========
            .route("fallback-route", r -> r
                .path("/fallback/**")
                .filters(f -> f
                    .rewritePath("/fallback/(?<segment>.*)", "/${segment}"))
                .uri("lb://API-GATEWAY"))
            
            .build();
    }
    
    /**
     * Конфигурация глобальных фильтров
     */
    @Bean
    public GlobalFilter globalFilter() {
        return (exchange, chain) -> {
            // Глобальная обработка запросов
            return chain.filter(exchange)
                .doOnSubscribe(s -> {
                    log.info("Request started: {} {}", 
                        exchange.getRequest().getMethod(),
                        exchange.getRequest().getURI());
                })
                .doOnSuccess(v -> {
                    log.info("Request completed successfully");
                })
                .doOnError(throwable -> {
                    log.error("Request failed: {}", throwable.getMessage());
                });
        };
    }
}