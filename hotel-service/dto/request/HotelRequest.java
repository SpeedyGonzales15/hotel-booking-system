package com.hotelbooking.hotelservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Запрос на создание/обновление отеля")
public class HotelRequest {
    
    @NotBlank(message = "Название отеля обязательно")
    @Size(max = 100, message = "Название отеля не должно превышать 100 символов")
    @Schema(description = "Название отеля", example = "Grand Hotel", required = true)
    private String name;
    
    @NotBlank(message = "Адрес отеля обязателен")
    @Size(max = 200, message = "Адрес не должен превышать 200 символов")
    @Schema(description = "Адрес отеля", example = "123 Main Street", required = true)
    private String address;
    
    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    @Schema(description = "Описание отеля", example = "Luxury hotel in city center")
    private String description;
    
    @Size(max = 100, message = "Город не должен превышать 100 символов")
    @Schema(description = "Город", example = "Moscow")
    private String city;
    
    @Size(max = 100, message = "Страна не должна превышать 100 символов")
    @Schema(description = "Страна", example = "Russia")
    private String country;
    
    @Size(max = 20, message = "Телефон не должен превышать 20 символов")
    @Schema(description = "Телефон", example = "+7 (495) 123-45-67")
    private String phone;
    
    @Size(max = 100, message = "Email не должен превышать 100 символов")
    @Schema(description = "Email", example = "info@grandhotel.com")
    private String email;
    
    @Schema(description = "Количество звезд (1-5)", example = "5", minimum = "1", maximum = "5")
    private Integer starRating;
    
    @Schema(description = "Общее количество номеров", example = "100")
    private Integer totalRooms;
    
    @Schema(description = "Активен ли отель", example = "true")
    private boolean active = true;
}