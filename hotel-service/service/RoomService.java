package com.hotelbooking.hotelservice.service;

import com.hotelbooking.hotelservice.dto.request.AvailabilityRequest;
import com.hotelbooking.hotelservice.dto.request.RoomRequest;
import com.hotelbooking.hotelservice.dto.response.AvailabilityResponse;
import com.hotelbooking.hotelservice.dto.response.RoomResponse;
import com.hotelbooking.hotelservice.entity.Booking;
import com.hotelbooking.hotelservice.entity.Hotel;
import com.hotelbooking.hotelservice.entity.Room;
import com.hotelbooking.hotelservice.exception.ResourceNotFoundException;
import com.hotelbooking.hotelservice.exception.RoomNotAvailableException;
import com.hotelbooking.hotelservice.mapper.RoomMapper;
import com.hotelbooking.hotelservice.repository.BookingRepository;
import com.hotelbooking.hotelservice.repository.HotelRepository;
import com.hotelbooking.hotelservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {
    
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final RoomMapper roomMapper;
    private final IdempotencyService idempotencyService;
    private final RecommendationService recommendationService;
    
    /**
     * Создание нового номера в отеле
     */
    @Transactional
    @CacheEvict(value = {"rooms", "availability"}, allEntries = true)
    public RoomResponse createRoom(RoomRequest request) {
        log.info("Creating new room in hotel: {}", request.getHotelId());
        
        Hotel hotel = hotelRepository.findById(request.getHotelId())
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
        
        // Проверка уникальности номера в отеле
        if (roomRepository.existsByHotelIdAndNumber(hotel.getId(), request.getNumber())) {
            throw new IllegalArgumentException("Номер с таким названием уже существует в этом отеле");
        }
        
        Room room = roomMapper.toEntity(request);
        room.setHotel(hotel);
        room = roomRepository.save(room);
        
        log.info("Room created with id: {} in hotel: {}", room.getId(), hotel.getId());
        return roomMapper.toResponse(room);
    }
    
    /**
     * Получение номера по ID
     */
    @Cacheable(value = "rooms", key = "#id")
    public RoomResponse getRoomById(Long id) {
        log.debug("Getting room by id: {}", id);
        
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Номер не найден"));
        
        return enrichRoomResponse(room);
    }
    
    /**
     * Получение всех номеров в отеле с пагинацией
     */
    @Cacheable(value = "rooms", key = "'hotel-' + #hotelId + '-page-' + #pageable.pageNumber + '-size-' + #pageable.pageSize")
    public Page<RoomResponse> getRoomsByHotel(Long hotelId, Pageable pageable) {
        log.debug("Getting rooms for hotel: {}, page: {}", hotelId, pageable.getPageNumber());
        
        Page<Room> rooms = roomRepository.findByHotelId(hotelId, pageable);
        return rooms.map(this::enrichRoomResponse);
    }
    
    /**
     * Получение всех доступных номеров в отеле
     */
    @Cacheable(value = "availability", key = "'hotel-' + #hotelId + '-available'")
    public List<RoomResponse> getAvailableRooms(Long hotelId) {
        log.debug("Getting available rooms for hotel: {}", hotelId);
        
        List<Room> rooms = roomRepository.findByHotelIdAndAvailableTrue(hotelId);
        return rooms.stream()
            .map(this::enrichRoomResponse)
            .toList();
    }
    
    /**
     * Проверка доступности конкретного номера на даты
     */
    @Cacheable(value = "availability", key = "'room-' + #roomId + '-from-' + #request.startDate + '-to-' + #request.endDate")
    public AvailabilityResponse checkRoomAvailability(Long roomId, AvailabilityRequest request) {
        log.debug("Checking availability for room: {} from {} to {}", 
            roomId, request.getStartDate(), request.getEndDate());
        
        validateDateRange(request);
        
        Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Номер не найден"));
        
        boolean isAvailable = isRoomAvailable(room, request.getStartDate(), request.getEndDate());
        
        int nights = calculateNights(request.getStartDate(), request.getEndDate());
        double totalPrice = nights * room.getPrice();
        
        return AvailabilityResponse.builder()
            .roomId(roomId)
            .available(isAvailable)
            .message(isAvailable ? "Номер доступен на выбранные даты" : "Номер занят на выбранные даты")
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .totalPrice(totalPrice)
            .nights(nights)
            .build();
    }
    
    /**
     * Подтверждение доступности номера с блокировкой (идемпотентная операция)
     */
    @Transactional
    public boolean confirmRoomAvailability(Long roomId, LocalDate startDate, LocalDate endDate, String correlationId) {
        log.info("Confirming availability for room: {} with correlationId: {}", roomId, correlationId);
        
        // Проверка идемпотентности
        Boolean cachedResult = idempotencyService.getCachedResult(correlationId, Boolean.class);
        if (cachedResult != null) {
            log.info("Returning cached result for correlationId: {}", correlationId);
            return cachedResult;
        }
        
        validateDateRange(startDate, endDate);
        
        // Блокирующая операция с пессимистической блокировкой
        Room room = roomRepository.findByIdWithLock(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Номер не найден"));
        
        if (!room.isAvailable()) {
            log.warn("Room {} is not available for booking", roomId);
            idempotencyService.cacheResult(correlationId, false, 3600);
            return false;
        }
        
        // Проверка конфликтующих бронирований
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
            roomId, startDate, endDate);
        
        if (!conflictingBookings.isEmpty()) {
            log.warn("Room {} has conflicting bookings", roomId);
            idempotencyService.cacheResult(correlationId, false, 3600);
            return false;
        }
        
        // Создание временного бронирования (блокировка слота)
        Booking pendingBooking = Booking.builder()
            .room(room)
            .startDate(startDate)
            .endDate(endDate)
            .status(Booking.BookingStatus.PENDING)
            .correlationId(correlationId)
            .notes("Временная блокировка для подтверждения")
            .build();
        
        bookingRepository.save(pendingBooking);
        
        log.info("Room {} availability confirmed and temporarily locked", roomId);
        idempotencyService.cacheResult(correlationId, true, 3600);
        return true;
    }
    
    /**
     * Освобождение номера (компенсирующее действие)
     */
    @Transactional
    public void releaseRoom(Long roomId, String correlationId) {
        log.info("Releasing room: {} with correlationId: {}", roomId, correlationId);
        
        // Находим и удаляем временное бронирование
        bookingRepository.findByCorrelationId(correlationId)
            .ifPresent(booking -> {
                if (booking.getStatus() == Booking.BookingStatus.PENDING) {
                    bookingRepository.delete(booking);
                    log.info("Released temporary booking for room: {}", roomId);
                }
            });
    }
    
    /**
     * Обновление номера
     */
    @Transactional
    @CacheEvict(value = {"rooms", "availability"}, key = "#id")
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        log.info("Updating room: {}", id);
        
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Номер не найден"));
        
        // Если меняется отель, проверяем существование нового отеля
        if (!room.getHotel().getId().equals(request.getHotelId())) {
            Hotel newHotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
            room.setHotel(newHotel);
        }
        
        roomMapper.updateEntity(request, room);
        room = roomRepository.save(room);
        
        log.info("Room updated: {}", id);
        return enrichRoomResponse(room);
    }
    
    /**
     * Удаление номера
     */
    @Transactional
    @CacheEvict(value = {"rooms", "availability"}, allEntries = true)
    public void deleteRoom(Long id) {
        log.info("Deleting room: {}", id);
        
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Номер не найден"));
        
        // Проверяем, нет ли активных бронирований
        List<Booking> activeBookings = bookingRepository.findByRoomIdAndStatus(
            id, Booking.BookingStatus.CONFIRMED);
        
        if (!activeBookings.isEmpty()) {
            throw new IllegalStateException("Нельзя удалить номер с активными бронированиями");
        }
        
        roomRepository.delete(room);
        log.info("Room deleted: {}", id);
    }
    
    /**
     * Получение рекомендованных номеров с алгоритмом равномерного распределения
     */
    @Cacheable(value = "recommendations", key = "'hotel-' + #hotelId + '-from-' + #startDate + '-to-' + #endDate")
    public List<RoomResponse> getRecommendedRooms(Long hotelId, LocalDate startDate, LocalDate endDate) {
        log.debug("Getting recommended rooms for hotel: {} from {} to {}", 
            hotelId, startDate, endDate);
        
        validateDateRange(startDate, endDate);
        
        List<Room> availableRooms = roomRepository.findAvailableRooms(hotelId, startDate, endDate);
        
        // Применяем алгоритм равномерного распределения
        List<Room> recommendedRooms = recommendationService.applyLoadBalancing(availableRooms);
        
        return recommendedRooms.stream()
            .map(this::enrichRoomResponse)
            .toList();
    }
    
    /**
     * Увеличение счетчика бронирований для номера
     */
    @Transactional
    public void incrementTimesBooked(Long roomId) {
        roomRepository.findById(roomId).ifPresent(room -> {
            room.incrementTimesBooked();
            roomRepository.save(room);
            log.debug("Incremented times booked for room: {}", roomId);
        });
    }
    
    /**
     * Проверка доступности номера
     */
    private boolean isRoomAvailable(Room room, LocalDate startDate, LocalDate endDate) {
        if (!room.isAvailable()) {
            return false;
        }
        
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
            room.getId(), startDate, endDate);
        
        return conflictingBookings.isEmpty();
    }
    
    /**
     * Валидация диапазона дат
     */
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Дата начала должна быть раньше даты окончания");
        }
        
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Дата начала не может быть в прошлом");
        }
        
        if (ChronoUnit.DAYS.between(startDate, endDate) > 30) {
            throw new IllegalArgumentException("Максимальный срок бронирования - 30 дней");
        }
    }
    
    private void validateDateRange(AvailabilityRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
    }
    
    /**
     * Расчет количества ночей
     */
    private int calculateNights(LocalDate startDate, LocalDate endDate) {
        return (int) ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * Обогащение ответа дополнительной информацией
     */
    private RoomResponse enrichRoomResponse(Room room) {
        RoomResponse response = roomMapper.toResponse(room);
        
        // Расчет коэффициента загруженности
        double averageOccupancy = roomRepository.getAverageOccupancy(room.getHotel().getId());
        if (averageOccupancy > 0) {
            double occupancyRate = room.getTimesBooked() / averageOccupancy;
            response.setOccupancyRate(Math.min(occupancyRate, 1.0));
        } else {
            response.setOccupancyRate(0.0);
        }
        
        return response;
    }
}