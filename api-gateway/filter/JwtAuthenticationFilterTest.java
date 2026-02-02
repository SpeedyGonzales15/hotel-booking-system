package com.hotelbooking.apigateway.filter;

import com.hotelbooking.apigateway.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class JwtAuthenticationFilterTest {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @MockBean
    private JwtService jwtService;
    
    @MockBean
    private WebFilterChain webFilterChain;
    
    @BeforeEach
    void setUp() {
        when(webFilterChain.filter(any())).thenReturn(Mono.empty());
    }
    
    @Test
    void testPublicEndpointNoAuthRequired() {
        MockServerHttpRequest request = MockServerHttpRequest
            .get("/api/bookings/users/register")
            .build();
        
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        jwtAuthenticationFilter.filter(exchange, webFilterChain).block();
        
        verify(webFilterChain, times(1)).filter(any());
        verify(jwtService, never()).validateToken(any());
    }
    
    @Test
    void testProtectedEndpointWithValidToken() {
        String validToken = "valid.jwt.token";
        
        when(jwtService.validateToken(validToken)).thenReturn(true);
        when(jwtService.extractUsername(validToken)).thenReturn("testuser");
        when(jwtService.extractRole(validToken)).thenReturn("USER");
        when(jwtService.extractUserId(validToken)).thenReturn(1L);
        
        MockServerHttpRequest request = MockServerHttpRequest
            .get("/api/bookings/bookings")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
            .build();
        
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        jwtAuthenticationFilter.filter(exchange, webFilterChain).block();
        
        verify(jwtService, times(1)).validateToken(validToken);
        verify(webFilterChain, times(1)).filter(any());
    }
    
    @Test
    void testProtectedEndpointWithInvalidToken() {
        String invalidToken = "invalid.jwt.token";
        
        when(jwtService.validateToken(invalidToken)).thenReturn(false);
        
        MockServerHttpRequest request = MockServerHttpRequest
            .get("/api/bookings/bookings")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + invalidToken)
            .build();
        
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        jwtAuthenticationFilter.filter(exchange, webFilterChain).block();
        
        verify(jwtService, times(1)).validateToken(invalidToken);
        verify(webFilterChain, times(1)).filter(any());
    }
}