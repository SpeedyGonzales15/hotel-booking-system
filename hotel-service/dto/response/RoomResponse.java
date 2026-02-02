package com.hotelbooking.hotelservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelbooking.hotelservice.entity.Room.RoomType;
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
@Schema(description = "Ответ с информацией о номере")
public class RoomResponse {
    
    @Schema(description = "ID номера", example = "1")
    private Long id;
    
    @Schema(description = "ID отеля", example = "1")
    private Long hotelId;
    
    @Schema(description = "Название отеля", example = "Grand Hotel")
    private String hotelName;
    
    @Schema(description = "Номер комнаты", example = "101")
    private String number;
    
    @Schema(description = "Тип номера", example = "STANDARD")
    private RoomType type;
    
    @Schema(description = "Цена за ночь", example = "100.0")
    private Double price;
    
    @Schema(description = "Вместимость", example = "2")
    private Integer capacity;
    
    @Schema(description = "Описание номера", example = "Комфортабельный номер с видом на море")
    private String description;
    
    @Schema(description = "Доступен ли номер", example = "true")
    private boolean available;
    
    @Schema(description = "Количество бронирований", example = "15")
    private Integer timesBooked;
    
    @Schema(description = "Удобства", example = "WiFi, TV, Mini-bar, Air conditioning")
    private String amenities;
    
    @Schema(description = "Этаж", example = "5")
    private Integer floor;
    
    @Schema(description = "Тип вида из окна", example = "SEA_VIEW")
    private String viewType;
    
    @Schema(description = "Площадь номера (кв.м)", example = "25.0")
    private Double sizeSqm;
    
    @Schema(description = "Коэффициент загруженности", example = "0.75")
    private Double occupancyRate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата создания", example = "2024-01-01 10:00:00")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата последнего обновления")
    private LocalDateTime updatedAt;
}