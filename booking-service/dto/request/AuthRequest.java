package com.hotelbooking.bookingservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на аутентификацию")
public class AuthRequest {
    
    @NotBlank(message = "Имя пользователя обязательно")
    @Schema(description = "Имя пользователя", example = "john_doe", required = true)
    private String username;
    
    @NotBlank(message = "Пароль обязателен")
    @Schema(description = "Пароль", example = "password123", required = true)
    private String password;
}