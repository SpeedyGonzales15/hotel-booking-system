package com.hotelbooking.bookingservice.controller;

import com.hotelbooking.bookingservice.dto.request.AuthRequest;
import com.hotelbooking.bookingservice.dto.request.UserRequest;
import com.hotelbooking.bookingservice.dto.response.AuthResponse;
import com.hotelbooking.bookingservice.dto.response.UserResponse;
import com.hotelbooking.bookingservice.service.AuthService;
import com.hotelbooking.bookingservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API для аутентификации и регистрации")
public class AuthController {
    
    private final AuthService authService;
    private final UserService userService;
    
    @Operation(
        summary = "Регистрация нового пользователя",
        description = "Регистрирует нового пользователя с ролью USER."
    )
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest request) {
        log.info("Registering new user: {}", request.getUsername());
        
        // Устанавливаем роль USER для регистрации
        request.setRole(com.hotelbooking.bookingservice.entity.User.Role.USER);
        
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(
        summary = "Аутентификация пользователя",
        description = "Аутентифицирует пользователя и возвращает JWT токен."
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());
        
        AuthResponse response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Проверка токена",
        description = "Проверяет валидность JWT токена."
    )
    @GetMapping("/validate")
    public ResponseEntity<Void> validateToken(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        boolean isValid = authService.validateToken(token);
        if (isValid) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @Operation(
        summary = "Получение текущего пользователя",
        description = "Возвращает информацию о текущем аутентифицированном пользователе."
    )
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        com.hotelbooking.bookingservice.entity.User user = authService.getCurrentUser();
        UserResponse response = UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .phone(user.getPhone())
            .role(user.getRole())
            .enabled(user.isEnabled())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
        
        return ResponseEntity.ok(response);
    }
}