package com.hotelbooking.hotelservice.controller;

import com.hotelbooking.hotelservice.dto.request.AvailabilityRequest;
import com.hotelbooking.hotelservice.dto.request.RoomRequest;
import com.hotelbooking.hotelservice.dto.response.AvailabilityResponse;
import com.hotelbooking.hotelservice.dto.response.RecommendationResponse;
import com.hotelbooking.hotelservice.dto.response.RoomResponse;
import com.hotelbooking.hotelservice.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "API для управления номерами")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {
    
    private final RoomService roomService;
    
    @Operation(
        summary = "Создание нового номера (ADMIN)",
        description = "Создает новый номер в отеле. Только для администраторов."
    )
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        log.info("Creating new room in hotel: {}", request.getHotelId());
        
        RoomResponse response = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(
        summary = "Получение номера по ID",
        description = "Возвращает информацию о номере."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<RoomResponse> getRoom(@PathVariable Long id) {
        RoomResponse response = roomService.getRoomById(id);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Получение номеров отеля",
        description = "Возвращает список номеров в указанном отеле с пагинацией."
    )
    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<RoomResponse>> getRoomsByHotel(
            @PathVariable Long hotelId,
            @PageableDefault(size = 20, sort = "number") Pageable pageable) {
        
        Page<RoomResponse> rooms = roomService.getRoomsByHotel(hotelId, pageable);
        return ResponseEntity.ok(rooms);
    }
    
    @Operation(
        summary = "Получение доступных номеров отеля",
        description = "Возвращает список доступных номеров в указанном отеле."
    )
    @GetMapping("/hotel/{hotelId}/available")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<RoomResponse>> getAvailableRooms(@PathVariable Long hotelId) {
        List<RoomResponse> rooms = roomService.getAvailableRooms(hotelId);
        return ResponseEntity.ok(rooms);
    }
    
    @Operation(
        summary = "Проверка доступности номера",
        description = "Проверяет доступность конкретного номера на указанные даты."
    )
    @GetMapping("/{id}/availability")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AvailabilityResponse> checkRoomAvailability(
            @PathVariable Long id,
            @Valid AvailabilityRequest request) {
        
        AvailabilityResponse response = roomService.checkRoomAvailability(id, request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Получение рекомендованных номеров",
        description = "Возвращает список рекомендованных номеров в отеле с применением алгоритма равномерного распределения."
    )
    @GetMapping("/recommend")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<RoomResponse>> getRecommendedRooms(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<RoomResponse> rooms = roomService.getRecommendedRooms(hotelId, startDate, endDate);
        return ResponseEntity.ok(rooms);
    }
    
    @Operation(
        summary = "Обновление номера (ADMIN)",
        description = "Обновляет информацию о номере. Только для администраторов."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {
        
        log.info("Updating room: {}", id);
        
        RoomResponse response = roomService.updateRoom(id, request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Удаление номера (ADMIN)",
        description = "Удаляет номер. Только для администраторов."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        log.info("Deleting room: {}", id);
        
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(
        summary = "Подтверждение доступности номера (INTERNAL)",
        description = "Подтверждает доступность номера и временно блокирует его. Используется в саге бронирования."
    )
    @PostMapping("/{id}/confirm-availability")
    public ResponseEntity<Boolean> confirmRoomAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader("X-Correlation-Id") String correlationId) {
        
        log.info("Confirming availability for room: {} with correlationId: {}", id, correlationId);
        
        boolean isAvailable = roomService.confirmRoomAvailability(id, startDate, endDate, correlationId);
        return ResponseEntity.ok(isAvailable);
    }
    
    @Operation(
        summary = "Освобождение номера (INTERNAL)",
        description = "Освобождает временно заблокированный номер. Компенсирующее действие в саге."
    )
    @PostMapping("/{id}/release")
    public ResponseEntity<Void> releaseRoom(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-Id") String correlationId) {
        
        log.info("Releasing room: {} with correlationId: {}", id, correlationId);
        
        roomService.releaseRoom(id, correlationId);
        return ResponseEntity.ok().build();
    }
}