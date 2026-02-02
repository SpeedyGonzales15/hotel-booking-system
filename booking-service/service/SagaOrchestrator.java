package com.hotelbooking.bookingservice.service;

import com.hotelbooking.bookingservice.client.HotelServiceClient;
import com.hotelbooking.bookingservice.entity.Booking;
import com.hotelbooking.bookingservice.entity.Booking.BookingStatus;
import com.hotelbooking.bookingservice.exception.BookingException;
import com.hotelbooking.bookingservice.repository.BookingRepository;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Оркестратор саги для распределенной транзакции бронирования
 * Реализует паттерн "Сага с компенсацией"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SagaOrchestrator {
    
    private final BookingRepository bookingRepository;
    private final HotelServiceClient hotelServiceClient;
    
    /**
     * Выполнение саги бронирования
     * 1. Шаг 1: Создание бронирования в статусе PENDING (уже выполнено)
     * 2. Шаг 2: Подтверждение доступности номера в Hotel Service
     * 3. Шаг 3: Подтверждение бронирования или компенсация
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @CircuitBreaker(name = "hotelService", fallbackMethod = "executeBookingSagaFallback")
    @Retry(name = "hotelService")
    public Booking executeBookingSaga(Booking booking) {
        log.info("Starting booking saga for booking {} with correlationId {}", 
            booking.getId(), booking.getCorrelationId());
        
        try {
            // Шаг 2: Подтверждение доступности номера
            boolean availabilityConfirmed = confirmRoomAvailability(booking);
            
            if (availabilityConfirmed) {
                // Шаг 3: Подтверждение бронирования
                return confirmBooking(booking);
            } else {
                // Компенсация: номер недоступен
                return compensateBooking(booking, "Номер недоступен на выбранные даты");
            }
            
        } catch (FeignException.ServiceUnavailable | FeignException.GatewayTimeout e) {
            // Таймаут или сервис недоступен - компенсация
            log.error("Hotel service timeout/unavailable for booking {}: {}", 
                booking.getId(), e.getMessage());
            return compensateBooking(booking, "Сервис отелей временно недоступен");
            
        } catch (FeignException e) {
            // Другие ошибки Feign - компенсация
            log.error("Hotel service error for booking {}: {}", booking.getId(), e.getMessage());
            return compensateBooking(booking, "Ошибка при подтверждении доступности номера");
            
        } catch (Exception e) {
            // Любая другая ошибка - компенсация
            log.error("Unexpected error in booking saga for booking {}: {}", 
                booking.getId(), e.getMessage(), e);
            return compensateBooking(booking, "Внутренняя ошибка системы");
        }
    }
    
    /**
     * Подтверждение доступности номера в Hotel Service
     */
    private boolean confirmRoomAvailability(Booking booking) {
        log.debug("Confirming room availability for booking {}", booking.getId());
        
        try {
            return hotelServiceClient.confirmRoomAvailability(
                booking.getRoomId(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getCorrelationId()
            );
            
        } catch (FeignException.NotFound e) {
            log.error("Room {} not found for booking {}", booking.getRoomId(), booking.getId());
            return false;
        }
    }
    
    /**
     * Подтверждение бронирования (успешное завершение саги)
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Booking confirmBooking(Booking booking) {
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        booking = bookingRepository.save(booking);
        
        log.info("Booking {} confirmed successfully", booking.getId());
        return booking;
    }
    
    /**
     * Компенсация бронирования (откат при ошибке)
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Booking compensateBooking(Booking booking, String reason) {
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking = bookingRepository.save(booking);
        
        // Попытка освободить номер в Hotel Service (компенсирующее действие)
        try {
            hotelServiceClient.releaseRoom(booking.getRoomId(), booking.getCorrelationId());
            log.debug("Room released during compensation for booking {}", booking.getId());
        } catch (Exception e) {
            log.warn("Failed to release room during compensation for booking {}: {}", 
                booking.getId(), e.getMessage());
            // Продолжаем даже если не удалось освободить номер
        }
        
        log.warn("Booking {} cancelled: {}", booking.getId(), reason);
        return booking;
    }
    
    /**
     * Fallback метод для саги
     */
    private Booking executeBookingSagaFallback(Booking booking, Throwable t) {
        log.error("Saga fallback triggered for booking {}: {}", booking.getId(), t.getMessage());
        return compensateBooking(booking, "Сервис отелей недоступен");
    }
}