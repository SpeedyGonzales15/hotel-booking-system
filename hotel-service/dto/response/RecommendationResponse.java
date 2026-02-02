package com.hotelbooking.hotelservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с рекомендованными номерами")
public class RecommendationResponse {
    
    @Schema(description = "ID отеля", example = "1")
    private Long hotelId;
    
    @Schema(description = "Название отеля", example = "Grand Hotel")
    private String hotelName;
    
    @Schema(description = "Количество найденных номеров", example = "5")
    private Integer totalRooms;
    
    @Schema(description = "Список рекомендованных номеров")
    private List<RecommendedRoom> rooms;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Рекомендованный номер")
    public static class RecommendedRoom {
        
        @Schema(description = "ID номера", example = "1")
        private Long id;
        
        @Schema(description = "Номер комнаты", example = "101")
        private String number;
        
        @Schema(description = "Тип номера", example = "STANDARD")
        private String type;
        
        @Schema(description = "Цена за ночь", example = "100.0")
        private Double price;
        
        @Schema(description = "Вместимость", example = "2")
        private Integer capacity;
        
        @Schema(description = "Количество бронирований", example = "15")
        private Integer timesBooked;
        
        @Schema(description = "Удобства", example = "WiFi, TV, Mini-bar")
        private String amenities;
        
        @Schema(description = "Общая цена за период", example = "400.0")
        private Double totalPrice;
        
        @Schema(description = "Коэффициент загруженности", example = "0.75")
        private Double occupancyRate;
    }
}