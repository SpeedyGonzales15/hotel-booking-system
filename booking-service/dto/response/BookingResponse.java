package com.hotelbooking.bookingservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelbooking.bookingservice.entity.Booking.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с информацией о бронировании")
public class BookingResponse {
    
    @Schema(description = "ID бронирования", example = "1")
    private Long id;
    
    @Schema(description = "ID пользователя", example = "1")
    private Long userId;
    
    @Schema(description = "Имя пользователя", example = "john_doe")
    private String username;
    
    @Schema(description = "ID номера", example = "101")
    private Long roomId;
    
    @Schema(description = "ID отеля", example = "1")
    private Long hotelId;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата начала бронирования", example = "2024-12-01")
    private LocalDate startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата окончания бронирования", example = "2024-12-05")
    private LocalDate endDate;
    
    @Schema(description = "Статус бронирования", example = "CONFIRMED")
    private BookingStatus status;
    
    @Schema(description = "Общая стоимость", example = "500.00")
    private Double totalPrice;
    
    @Schema(description = "Дополнительные заметки", example = "Номер с видом на море")
    private String notes;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата создания бронирования", example = "2024-11-01 10:30:00")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата подтверждения бронирования", example = "2024-11-01 10:31:00")
    private LocalDateTime confirmedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Дата отмены бронирования")
    private LocalDateTime cancelledAt;
    
    @Schema(description = "Количество ночей", example = "4")
    public Integer getNights() {
        if (startDate != null && endDate != null) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        }
        return 0;
    }
}