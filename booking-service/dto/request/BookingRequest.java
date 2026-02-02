package com.hotelbooking.bookingservice.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание бронирования")
public class BookingRequest {
    
    @Schema(description = "ID номера (обязателен если autoSelect = false)", example = "1")
    private Long roomId;
    
    @Schema(description = "ID отеля (обязателен если autoSelect = true)", example = "1")
    private Long hotelId;
    
    @NotNull(message = "Дата начала бронирования обязательна")
    @Future(message = "Дата начала должна быть в будущем")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата начала бронирования", example = "2024-12-01", required = true)
    private LocalDate startDate;
    
    @NotNull(message = "Дата окончания бронирования обязательна")
    @Future(message = "Дата окончания должна быть в будущем")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата окончания бронирования", example = "2024-12-05", required = true)
    private LocalDate endDate;
    
    @Builder.Default
    @Schema(description = "Флаг автоматического подбора номера", example = "false")
    private boolean autoSelect = false;
    
    @Schema(description = "Дополнительные заметки к бронированию", example = "Номер с видом на море")
    private String notes;
}