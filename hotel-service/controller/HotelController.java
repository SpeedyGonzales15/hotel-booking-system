package com.hotelbooking.hotelservice.controller;

import com.hotelbooking.hotelservice.dto.request.HotelRequest;
import com.hotelbooking.hotelservice.dto.response.HotelResponse;
import com.hotelbooking.hotelservice.service.HotelService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotel Management", description = "API для управления отелями")
@SecurityRequirement(name = "bearerAuth")
public class HotelController {
    
    private final HotelService hotelService;
    
    @Operation(
        summary = "Создание нового отеля (ADMIN)",
        description = "Создает новый отель. Только для администраторов."
    )
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        log.info("Creating new hotel: {}", request.getName());
        
        HotelResponse response = hotelService.createHotel(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(
        summary = "Получение отеля по ID",
        description = "Возвращает информацию об отеле. Доступно всем аутентифицированным пользователям."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HotelResponse> getHotel(@PathVariable Long id) {
        HotelResponse response = hotelService.getHotelById(id);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Получение всех активных отелей",
        description = "Возвращает список всех активных отелей с пагинацией."
    )
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<HotelResponse>> getAllHotels(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        
        Page<HotelResponse> hotels = hotelService.getAllHotels(pageable);
        return ResponseEntity.ok(hotels);
    }
    
    @Operation(
        summary = "Поиск отелей по городу",
        description = "Возвращает список отелей в указанном городе."
    )
    @GetMapping("/city/{city}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<HotelResponse>> getHotelsByCity(@PathVariable String city) {
        List<HotelResponse> hotels = hotelService.getHotelsByCity(city);
        return ResponseEntity.ok(hotels);
    }
    
    @Operation(
        summary = "Поиск отелей по стране",
        description = "Возвращает список отелей в указанной стране."
    )
    @GetMapping("/country/{country}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<HotelResponse>> getHotelsByCountry(@PathVariable String country) {
        List<HotelResponse> hotels = hotelService.getHotelsByCountry(country);
        return ResponseEntity.ok(hotels);
    }
    
    @Operation(
        summary = "Поиск отелей по названию",
        description = "Возвращает список отелей, содержащих указанную строку в названии."
    )
    @GetMapping("/search")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<HotelResponse>> searchHotels(
            @RequestParam @Parameter(description = "Поисковый запрос") String query) {
        
        List<HotelResponse> hotels = hotelService.searchHotels(query);
        return ResponseEntity.ok(hotels);
    }
    
    @Operation(
        summary = "Обновление отеля (ADMIN)",
        description = "Обновляет информацию об отеле. Только для администраторов."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponse> updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody HotelRequest request) {
        
        log.info("Updating hotel: {}", id);
        
        HotelResponse response = hotelService.updateHotel(id, request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Удаление отеля (ADMIN)",
        description = "Деактивирует отель. Только для администраторов."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        log.info("Deleting hotel: {}", id);
        
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(
        summary = "Активация отеля (ADMIN)",
        description = "Активирует ранее деактивированный отель. Только для администраторов."
    )
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateHotel(@PathVariable Long id) {
        log.info("Activating hotel: {}", id);
        
        hotelService.activateHotel(id);
        return ResponseEntity.ok().build();
    }
}