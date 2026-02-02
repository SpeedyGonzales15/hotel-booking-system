package com.hotelbooking.bookingservice.service;

import com.hotelbooking.bookingservice.client.HotelServiceClient;
import com.hotelbooking.bookingservice.client.dto.RoomRecommendationResponse;
import com.hotelbooking.bookingservice.dto.request.BookingRequest;
import com.hotelbooking.bookingservice.dto.response.BookingResponse;
import com.hotelbooking.bookingservice.entity.Booking;
import com.hotelbooking.bookingservice.entity.Booking.BookingStatus;
import com.hotelbooking.bookingservice.entity.User;
import com.hotelbooking.bookingservice.exception.BookingException;
import com.hotelbooking.bookingservice.exception.ResourceNotFoundException;
import com.hotelbooking.bookingservice.mapper.BookingMapper;
import com.hotelbooking.bookingservice.repository.BookingRepository;
import com.hotelbooking.bookingservice.repository.UserRepository;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {
    
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HotelServiceClient hotelServiceClient;
    private final BookingMapper bookingMapper;
    private final SagaOrchestrator sagaOrchestrator;
    private final IdempotencyService idempotencyService;
    
    private static final double DEFAULT_PRICE_PER_NIGHT = 100.0;
    
    /**
     * Создание нового бронирования с поддержкой идемпотентности
     */
    @Transactional
    @CircuitBreaker(name = "hotelService", fallbackMethod = "createBookingFallback")
    @Retry(name = "hotelService")
    public BookingResponse createBooking(BookingRequest request, Long userId, String idempotencyKey) {
        
        // Проверка идемпотентности
        if (idempotencyKey != null) {
            BookingResponse cachedResponse = idempotencyService.getCachedResponse(idempotencyKey, BookingResponse.class);
            if (cachedResponse != null) {
                log.info("Returning cached response for idempotency key: {}", idempotencyKey);
                return cachedResponse;
            }
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
        
        validateBookingRequest(request);
        
        // Генерация correlation ID для саги
        String correlationId = UUID.randomUUID().toString();
        
        // Если включен автоподбор, получаем рекомендованный номер
        Long roomId = request.getRoomId();
        if (request.isAutoSelect()) {
            roomId = getRecommendedRoom(request.getHotelId(), request.getStartDate(), request.getEndDate());
            log.info("Auto-selected room {} for hotel {}", roomId, request.getHotelId());
        }
        
        // Расчет стоимости
        int nights = calculateNights(request.getStartDate(), request.getEndDate());
        double totalPrice = nights * DEFAULT_PRICE_PER_NIGHT;
        
        // Создание бронирования в статусе PENDING
        Booking booking = Booking.builder()
            .user(user)
            .roomId(roomId)
            .hotelId(request.getHotelId())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .status(BookingStatus.PENDING)
            .totalPrice(totalPrice)
            .correlationId(correlationId)
            .notes(request.getNotes())
            .build();
        
        booking = bookingRepository.save(booking);
        log.info("Booking created with id: {} and status: {}", booking.getId(), booking.getStatus());
        
        try {
            // Запуск саги для подтверждения бронирования
            Booking confirmedBooking = sagaOrchestrator.executeBookingSaga(booking);
            
            BookingResponse response = bookingMapper.toResponse(confirmedBooking);
            
            // Кэширование ответа для идемпотентности
            if (idempotencyKey != null) {
                idempotencyService.cacheResponse(idempotencyKey, response, 3600); // 1 час
            }
            
            return response;
            
        } catch (Exception e) {
            log.error("Failed to create booking: {}", e.getMessage());
            
            // Автоматическая отмена при ошибке
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            bookingRepository.save(booking);
            
            throw new BookingException("Не удалось создать бронирование: " + e.getMessage());
        }
    }
    
    /**
     * Получение рекомендованного номера
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "getRecommendedRoomFallback")
    private Long getRecommendedRoom(Long hotelId, LocalDate startDate, LocalDate endDate) {
        try {
            RoomRecommendationResponse recommendation = hotelServiceClient.getRecommendedRooms(
                hotelId, startDate, endDate
            );
            
            if (recommendation.getRooms() == null || recommendation.getRooms().isEmpty()) {
                throw new BookingException("Нет доступных номеров в указанном отеле на выбранные даты");
            }
            
            // Возвращаем первый рекомендованный номер (уже отсортирован по times_booked)
            return recommendation.getRooms().get(0).getId();
            
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Отель с ID " + hotelId + " не найден");
        } catch (FeignException e) {
            log.error("Error getting room recommendation: {}", e.getMessage());
            throw new BookingException("Ошибка при получении рекомендаций по номерам");
        }
    }
    
    private Long getRecommendedRoomFallback(Long hotelId, LocalDate startDate, LocalDate endDate, Throwable t) {
        log.error("Fallback: Cannot get room recommendation for hotel {}", hotelId, t);
        throw new BookingException("Сервис подбора номеров временно недоступен");
    }
    
    /**
     * Получение бронирования по ID с проверкой прав доступа
     */
    public BookingResponse getBookingById(Long bookingId, Long userId, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Бронирование не найдено"));
        
        // Проверка прав доступа
        if (!isAdmin && !booking.getUser().getId().equals(userId)) {
            throw new BookingException("У вас нет доступа к этому бронированию");
        }
        
        return bookingMapper.toResponse(booking);
    }
    
    /**
     * Получение всех бронирований пользователя с пагинацией
     */
    public Page<BookingResponse> getUserBookings(Long userId, Pageable pageable) {
        Page<Booking> bookings = bookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return bookings.map(bookingMapper::toResponse);
    }
    
    /**
     * Получение всех бронирований (для администратора)
     */
    public Page<BookingResponse> getAllBookings(Pageable pageable) {
        Page<Booking> bookings = bookingRepository.findAll(pageable);
        return bookings.map(bookingMapper::toResponse);
    }
    
    /**
     * Отмена бронирования
     */
    @Transactional
    public BookingResponse cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Бронирование не найдено"));
        
        // Проверка прав доступа
        if (!booking.getUser().getId().equals(userId)) {
            throw new BookingException("Вы можете отменять только свои бронирования");
        }
        
        // Проверка статуса
        if (booking.getStatus() != BookingStatus.CONFIRMED && 
            booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingException("Можно отменять только подтвержденные или ожидающие бронирования");
        }
        
        // Проверка даты (нельзя отменять начавшееся бронирование)
        if (booking.getStartDate().isBefore(LocalDate.now())) {
            throw new BookingException("Нельзя отменять уже начавшееся бронирование");
        }
        
        // Освобождение номера в Hotel Service
        try {
            hotelServiceClient.releaseRoom(booking.getRoomId(), UUID.randomUUID().toString());
        } catch (Exception e) {
            log.error("Failed to release room during cancellation: {}", e.getMessage());
            // Продолжаем отмену даже если не удалось освободить номер
        }
        
        // Обновление статуса
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking = bookingRepository.save(booking);
        
        log.info("Booking {} cancelled by user {}", bookingId, userId);
        
        return bookingMapper.toResponse(booking);
    }
    
    /**
     * Автоматическая отмена старых PENDING бронирований
     */
    @Async
    @Transactional
    public CompletableFuture<Void> cleanupOldPendingBookings() {
        log.info("Starting cleanup of old pending bookings");
        
        LocalDate cutoffDate = LocalDate.now().minusDays(1);
        List<Booking> oldPendingBookings = bookingRepository.findOldPendingBookings(
            BookingStatus.PENDING, cutoffDate
        );
        
        int cancelledCount = 0;
        for (Booking booking : oldPendingBookings) {
            try {
                booking.setStatus(BookingStatus.CANCELLED);
                booking.setCancelledAt(LocalDateTime.now());
                bookingRepository.save(booking);
                cancelledCount++;
                
                log.debug("Cancelled old pending booking: {}", booking.getId());
            } catch (Exception e) {
                log.error("Error cancelling booking {}: {}", booking.getId(), e.getMessage());
            }
        }
        
        log.info("Cleanup completed: {} bookings cancelled", cancelledCount);
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Валидация запроса на бронирование
     */
    private void validateBookingRequest(BookingRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BookingException("Дата начала должна быть раньше даты окончания");
        }
        
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new BookingException("Дата начала не может быть в прошлом");
        }
        
        if (calculateNights(request.getStartDate(), request.getEndDate()) > 30) {
            throw new BookingException("Максимальный срок бронирования - 30 дней");
        }
        
        if (!request.isAutoSelect() && request.getRoomId() == null) {
            throw new BookingException("ID номера обязателен при отключенном автоподборе");
        }
        
        if (request.isAutoSelect() && request.getHotelId() == null) {
            throw new BookingException("ID отеля обязателен при включенном автоподборе");
        }
    }
    
    /**
     * Расчет количества ночей
     */
    private int calculateNights(LocalDate startDate, LocalDate endDate) {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * Fallback метод для создания бронирования
     */
    private BookingResponse createBookingFallback(BookingRequest request, Long userId, String idempotencyKey, Throwable t) {
        log.error("Fallback triggered for booking creation: {}", t.getMessage());
        throw new BookingException("Сервис отелей временно недоступен. Пожалуйста, попробуйте позже.");
    }
}