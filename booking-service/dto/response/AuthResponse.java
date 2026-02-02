package com.hotelbooking.bookingservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с JWT токеном")
public class AuthResponse {
    
    @Schema(description = "JWT токен", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;
    
    @Schema(description = "Тип токена", example = "Bearer")
    private String type;
    
    @Schema(description = "ID пользователя", example = "1")
    private Long userId;
    
    @Schema(description = "Имя пользователя", example = "john_doe")
    private String username;
    
    @Schema(description = "Роль пользователя", example = "USER")
    private String role;
    
    @Schema(description = "Время истечения токена в секундах", example = "3600")
    private Long expiresIn;
}