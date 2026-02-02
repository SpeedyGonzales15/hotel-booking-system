package com.hotelbooking.bookingservice.dto.request;

import com.hotelbooking.bookingservice.entity.User.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание/обновление пользователя")
public class UserRequest {
    
    @NotBlank(message = "Имя пользователя обязательно")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Schema(description = "Имя пользователя", example = "john_doe", required = true)
    private String username;
    
    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, max = 100, message = "Пароль должен быть от 6 до 100 символов")
    @Schema(description = "Пароль", example = "password123", required = true)
    private String password;
    
    @Email(message = "Некорректный email адрес")
    @Size(max = 100, message = "Email должен быть не более 100 символов")
    @Schema(description = "Email адрес", example = "john@example.com")
    private String email;
    
    @Size(max = 100, message = "Имя должно быть не более 100 символов")
    @Schema(description = "Имя", example = "John")
    private String firstName;
    
    @Size(max = 100, message = "Фамилия должна быть не более 100 символов")
    @Schema(description = "Фамилия", example = "Doe")
    private String lastName;
    
    @Size(max = 20, message = "Телефон должен быть не более 20 символов")
    @Schema(description = "Телефон", example = "+1234567890")
    private String phone;
    
    @Schema(description = "Роль пользователя", example = "USER")
    private Role role;
}