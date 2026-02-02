package com.hotelbooking.hotelservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ со статистикой загруженности")
public class OccupancyStatsResponse {
    
    @Schema(description = "ID отеля", example = "1")
    private Long hotelId;
    
    @Schema(description = "Название отеля", example = "Grand Hotel")
    private String hotelName;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Начало периода", example = "2024-01-01")
    private LocalDate periodStart;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Конец периода", example = "2024-01-31")
    private LocalDate periodEnd;
    
    @Schema(description = "Общее количество номеров", example = "100")
    private Integer totalRooms;
    
    @Schema(description = "Доступные номера", example = "85")
    private Integer availableRooms;
    
    @Schema(description = "Количество бронирований в период", example = "150")
    private Integer bookingsCount;
    
    @Schema(description = "Коэффициент загруженности", example = "0.75")
    private Double occupancyRate;
    
    @Schema(description = "Бронирования по типам номеров")
    private Map<String, Long> bookingsByType;
    
    @Schema(description = "Самые популярные номера")
    private List<PopularRoom> popularRooms;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Статистика загруженности номера")
    public static class RoomOccupancyStats {
        
        @Schema(description = "ID номера", example = "1")
        private Long roomId;
        
        @Schema(description = "Номер комнаты", example = "101")
        private String roomNumber;
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        @Schema(description = "Начало периода", example = "2024-01-01")
        private LocalDate periodStart;
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        @Schema(description = "Конец периода", example = "2024-01-31")
        private LocalDate periodEnd;
        
        @Schema(description = "Всего дней в периоде", example = "31")
        private Integer totalDays;
        
        @Schema(description = "Занятые дни", example = "23")
        private Integer occupiedDays;
        
        @Schema(description = "Коэффициент загруженности", example = "0.74")
        private Double occupancyRate;
        
        @Schema(description = "Количество бронирований", example = "15")
        private Integer timesBooked;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Популярный номер")
    public static class PopularRoom {
        
        @Schema(description = "ID номера", example = "1")
        private Long roomId;
        
        @Schema(description = "Номер комнаты", example = "101")
        private String roomNumber;
        
        @Schema(description = "Тип номера", example = "STANDARD")
        private String roomType;
        
        @Schema(description = "Количество бронирований", example = "15")
        private Integer timesBooked;
    }
}