package com.hotelbooking.bookingservice.controller;

import com.hotelbooking.bookingservice.dto.request.BookingRequest;
import com.hotelbooking.bookingservice.dto.response.BookingResponse;
import com.hotelbooking.bookingservice.service.AuthService;
import com.hotelbooking.bookingservice.service.BookingService;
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

@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "API для управления бронированиями")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {
    
    private final BookingService bookingService;
    private final AuthService authService;
    
    @Operation(
        summary = "Создание нового бронирования",
        description = "Создает новое бронирование. Поддерживает автоподбор номера."
    )
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request,
            @RequestHeader(value = "X-Idempotency-Key", required = false) 
            @Parameter(description = "Ключ идемпотентности") String idempotencyKey) {
        
        Long userId = authService.getCurrentUserId();
        log.info("Creating booking for user {} with idempotency key: {}", userId, idempotencyKey);
        
        BookingResponse response = bookingService.createBooking(request, userId, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(
        summary = "Получение бронирования по ID",
        description = "Возвращает информацию о бронировании. Пользователи могут видеть только свои бронирования."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestParam(required = false) boolean admin) {
        
        Long userId = authService.getCurrentUserId();
        boolean isAdmin = authService.getCurrentUser().getRole() == com.hotelbooking.bookingservice.entity.User.Role.ADMIN;
        
        BookingResponse response = bookingService.getBookingById(id, userId, isAdmin);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Получение бронирований пользователя",
        description = "Возвращает список бронирований текущего пользователя с пагинацией."
    )
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<BookingResponse>> getUserBookings(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        
        Long userId = authService.getCurrentUserId();
        Page<BookingResponse> bookings = bookingService.getUserBookings(userId, pageable);
        return ResponseEntity.ok(bookings);
    }
    
    @Operation(
        summary = "Получение всех бронирований (ADMIN)",
        description = "Возвращает список всех бронирований в системе. Только для администраторов."
    )
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<BookingResponse>> getAllBookings(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        
        Page<BookingResponse> bookings = bookingService.getAllBookings(pageable);
        return ResponseEntity.ok(bookings);
    }
    
    @Operation(
        summary = "Отмена бронирования",
        description = "Отменяет бронирование. Пользователи могут отменять только свои бронирования."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id) {
        Long userId = authService.getCurrentUserId();
        
        BookingResponse response = bookingService.cancelBooking(id, userId);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Очистка старых PENDING бронирований (ADMIN)",
        description = "Автоматически отменяет старые PENDING бронирования. Только для администраторов."
    )
    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cleanupOldBookings() {
        bookingService.cleanupOldPendingBookings();
        return ResponseEntity.accepted().build();
    }
}