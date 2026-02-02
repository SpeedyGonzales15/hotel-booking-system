package com.hotelbooking.bookingservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelbooking.bookingservice.entity.User.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с информацией о пользователе")
public class UserResponse {
    
    @Schema(description = "ID пользователя", example = "1")
    private Long id;
    
    @Schema(description = "Имя пользователя", example = "john_doe")
    private String username;
    
    @Schema(description = "Email адрес", example = "john@example.com")
    private String email;
    
    @Schema(description = "Имя", example = "John")
    private String firstName;
    
    @Schema(description = "Фамилия", example = "Doe")
    private String lastName;
    
    @Schema(description = "Телефон", example = "+1234567890")
    private String phone;
    
    @Schema(description = "Роль пользователя", example = "USER")
    private Role role;
    
    @Schema(description = "Активен ли пользователь", example = "true")
    private boolean enabled;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата создания пользователя", example = "2024-01-01 10:00:00")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата последнего обновления пользователя")
    private LocalDateTime updatedAt;
}