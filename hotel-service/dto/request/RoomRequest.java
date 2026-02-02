package com.hotelbooking.hotelservice.dto.request;

import com.hotelbooking.hotelservice.entity.Room.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание/обновление номера")
public class RoomRequest {
    
    @NotNull(message = "ID отеля обязателен")
    @Schema(description = "ID отеля", example = "1", required = true)
    private Long hotelId;
    
    @NotBlank(message = "Номер комнаты обязателен")
    @Schema(description = "Номер комнаты", example = "101", required = true)
    private String number;
    
    @NotNull(message = "Тип номера обязателен")
    @Schema(description = "Тип номера", example = "STANDARD", required = true)
    private RoomType type;
    
    @NotNull(message = "Цена обязательна")
    @Positive(message = "Цена должна быть положительной")
    @Schema(description = "Цена за ночь", example = "100.0", required = true)
    private Double price;
    
    @NotNull(message = "Вместимость обязательна")
    @Positive(message = "Вместимость должна быть положительной")
    @Schema(description = "Вместимость (количество гостей)", example = "2", required = true)
    private Integer capacity;
    
    @Schema(description = "Описание номера", example = "Комфортабельный номер с видом на море")
    private String description;
    
    @Schema(description = "Доступен ли номер", example = "true")
    private boolean available = true;
    
    @Schema(description = "Удобства", example = "WiFi, TV, Mini-bar, Air conditioning")
    private String amenities;
    
    @Schema(description = "Этаж", example = "5")
    private Integer floor;
    
    @Schema(description = "Тип вида из окна", example = "SEA_VIEW")
    private String viewType;
    
    @Schema(description = "Площадь номера (кв.м)", example = "25.0")
    private Double sizeSqm;
}