package com.hotelbooking.bookingservice.client;

import com.hotelbooking.bookingservice.client.dto.RoomAvailabilityRequest;
import com.hotelbooking.bookingservice.client.dto.RoomAvailabilityResponse;
import com.hotelbooking.bookingservice.client.dto.RoomRecommendationResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@FeignClient(name = "hotel-service", path = "/api/rooms")
public interface HotelServiceClient {
    
    @PostMapping("/{roomId}/confirm-availability")
    @CircuitBreaker(name = "hotelService")
    boolean confirmRoomAvailability(
        @PathVariable("roomId") Long roomId,
        @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestHeader("X-Correlation-Id") String correlationId
    );
    
    @PostMapping("/{roomId}/release")
    @CircuitBreaker(name = "hotelService")
    void releaseRoom(
        @PathVariable("roomId") Long roomId,
        @RequestHeader("X-Correlation-Id") String correlationId
    );
    
    @GetMapping("/recommend")
    @CircuitBreaker(name = "hotelService")
    RoomRecommendationResponse getRecommendedRooms(
        @RequestParam("hotelId") Long hotelId,
        @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
    
    @GetMapping("/{roomId}/availability")
    @CircuitBreaker(name = "hotelService")
    RoomAvailabilityResponse checkRoomAvailability(
        @PathVariable("roomId") Long roomId,
        @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
}