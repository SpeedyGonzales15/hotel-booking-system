package com.hotelbooking.bookingservice.service;

import com.hotelbooking.bookingservice.dto.request.AuthRequest;
import com.hotelbooking.bookingservice.dto.response.AuthResponse;
import com.hotelbooking.bookingservice.entity.User;
import com.hotelbooking.bookingservice.exception.AuthException;
import com.hotelbooking.bookingservice.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    
    /**
     * Аутентификация пользователя и генерация JWT токена
     */
    public AuthResponse authenticate(AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = (User) authentication.getPrincipal();
            String token = jwtUtil.generateToken(user);
            
            log.info("User authenticated successfully: {}", user.getUsername());
            
            return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .expiresIn(jwtUtil.getExpirationTime() / 1000)
                .build();
            
        } catch (Exception e) {
            log.warn("Authentication failed for user: {}", request.getUsername());
            throw new AuthException("Неверное имя пользователя или пароль");
        }
    }
    
    /**
     * Проверка валидности токена
     */
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }
    
    /**
     * Получение текущего аутентифицированного пользователя
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthException("Пользователь не аутентифицирован");
        }
        
        String username = authentication.getName();
        return userService.loadUserByUsername(username);
    }
    
    /**
     * Получение ID текущего пользователя
     */
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}