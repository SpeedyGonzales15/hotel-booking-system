package com.hotelbooking.hotelservice.dto.request;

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
@Schema(description = "Запрос на проверку доступности номера")
public class AvailabilityRequest {
    
    @NotNull(message = "Дата начала обязательна")
    @Future(message = "Дата начала должна быть в будущем")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата начала", example = "2024-12-01", required = true)
    private LocalDate startDate;
    
    @NotNull(message = "Дата окончания обязательна")
    @Future(message = "Дата окончания должна быть в будущем")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата окончания", example = "2024-12-05", required = true)
    private LocalDate endDate;
}