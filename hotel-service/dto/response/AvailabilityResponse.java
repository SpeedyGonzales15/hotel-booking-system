package com.hotelbooking.hotelservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ о доступности номера")
public class AvailabilityResponse {
    
    @Schema(description = "ID номера", example = "1")
    private Long roomId;
    
    @Schema(description = "Доступен ли номер", example = "true")
    private boolean available;
    
    @Schema(description = "Сообщение", example = "Номер доступен на выбранные даты")
    private String message;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата начала", example = "2024-12-01")
    private LocalDate startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата окончания", example = "2024-12-05")
    private LocalDate endDate;
    
    @Schema(description = "Цена за весь период", example = "400.0")
    private Double totalPrice;
    
    @Schema(description = "Количество ночей", example = "4")
    private Integer nights;
}