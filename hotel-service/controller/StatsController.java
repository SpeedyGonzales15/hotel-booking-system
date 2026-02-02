package com.hotelbooking.hotelservice.controller;

import com.hotelbooking.hotelservice.dto.response.OccupancyStatsResponse;
import com.hotelbooking.hotelservice.service.OccupancyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "API для получения статистики загруженности")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {
    
    private final OccupancyService occupancyService;
    
    @Operation(
        summary = "Получение статистики загруженности отеля (ADMIN)",
        description = "Возвращает статистику загруженности отеля за указанный период. Только для администраторов."
    )
    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OccupancyStatsResponse> getHotelOccupancyStats(
            @PathVariable Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Getting occupancy stats for hotel: {} from {} to {}", hotelId, startDate, endDate);
        
        OccupancyStatsResponse stats = occupancyService.getHotelOccupancyStats(hotelId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }
    
    @Operation(
        summary = "Получение статистики загруженности номера (ADMIN)",
        description = "Возвращает статистику загруженности конкретного номера за указанный период. Только для администраторов."
    )
    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OccupancyStatsResponse.RoomOccupancyStats> getRoomOccupancyStats(
            @PathVariable Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Getting occupancy stats for room: {} from {} to {}", roomId, startDate, endDate);
        
        OccupancyStatsResponse.RoomOccupancyStats stats = 
            occupancyService.getRoomOccupancyStats(roomId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }
}