package com.hotelbooking.hotelservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@Schema(description = "Ответ с информацией об отеле")
public class HotelResponse {
    
    @Schema(description = "ID отеля", example = "1")
    private Long id;
    
    @Schema(description = "Название отеля", example = "Grand Hotel")
    private String name;
    
    @Schema(description = "Адрес отеля", example = "123 Main Street")
    private String address;
    
    @Schema(description = "Описание отеля", example = "Luxury hotel in city center")
    private String description;
    
    @Schema(description = "Город", example = "Moscow")
    private String city;
    
    @Schema(description = "Страна", example = "Russia")
    private String country;
    
    @Schema(description = "Телефон", example = "+7 (495) 123-45-67")
    private String phone;
    
    @Schema(description = "Email", example = "info@grandhotel.com")
    private String email;
    
    @Schema(description = "Количество звезд", example = "5")
    private Integer starRating;
    
    @Schema(description = "Общее количество номеров", example = "100")
    private Integer totalRooms;
    
    @Schema(description = "Количество доступных номеров", example = "85")
    private Integer availableRooms;
    
    @Schema(description = "Активен ли отель", example = "true")
    private boolean active;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата создания", example = "2024-01-01 10:00:00")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата последнего обновления")
    private LocalDateTime updatedAt;
}