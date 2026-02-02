package com.hotelbooking.hotelservice.service;

import com.hotelbooking.hotelservice.dto.response.OccupancyStatsResponse;
import com.hotelbooking.hotelservice.entity.Booking;
import com.hotelbooking.hotelservice.entity.Hotel;
import com.hotelbooking.hotelservice.entity.Room;
import com.hotelbooking.hotelservice.repository.BookingRepository;
import com.hotelbooking.hotelservice.repository.HotelRepository;
import com.hotelbooking.hotelservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OccupancyService {
    
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    
    /**
     * Получение статистики загруженности отеля
     */
    public OccupancyStatsResponse getHotelOccupancyStats(Long hotelId, LocalDate startDate, LocalDate endDate) {
        log.debug("Getting occupancy stats for hotel: {} from {} to {}", hotelId, startDate, endDate);
        
        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new RuntimeException("Отель не найден"));
        
        // Количество подтвержденных бронирований в период
        Long bookingsCount = bookingRepository.countBookingsInPeriod(hotelId, startDate, endDate);
        
        // Общее количество номеров
        List<Room> allRooms = roomRepository.findByHotelId(hotelId);
        int totalRooms = allRooms.size();
        
        // Доступные номера
        long availableRooms = allRooms.stream()
            .filter(Room::isAvailable)
            .count();
        
        // Коэффициент загруженности
        double occupancyRate = totalRooms > 0 ? (double) bookingsCount / totalRooms : 0.0;
        
        // Распределение по типам номеров
        Map<String, Long> bookingsByType = allRooms.stream()
            .collect(Collectors.groupingBy(
                room -> room.getType().name(),
                Collectors.summingLong(room -> {
                    Long roomBookings = bookingRepository.countBookingsInPeriod(hotelId, startDate, endDate);
                    return roomBookings != null ? roomBookings : 0L;
                })
            ));
        
        // Самые популярные номера
        List<Room> popularRooms = allRooms.stream()
            .sorted((r1, r2) -> r2.getTimesBooked().compareTo(r1.getTimesBooked()))
            .limit(5)
            .toList();
        
        return OccupancyStatsResponse.builder()
            .hotelId(hotelId)
            .hotelName(hotel.getName())
            .periodStart(startDate)
            .periodEnd(endDate)
            .totalRooms(totalRooms)
            .availableRooms((int) availableRooms)
            .bookingsCount(bookingsCount != null ? bookingsCount.intValue() : 0)
            .occupancyRate(occupancyRate)
            .bookingsByType(bookingsByType)
            .popularRooms(popularRooms.stream()
                .map(room -> OccupancyStatsResponse.PopularRoom.builder()
                    .roomId(room.getId())
                    .roomNumber(room.getNumber())
                    .roomType(room.getType().name())
                    .timesBooked(room.getTimesBooked())
                    .build())
                .toList())
            .build();
    }
    
    /**
     * Получение статистики загруженности номера
     */
    public OccupancyStatsResponse.RoomOccupancyStats getRoomOccupancyStats(Long roomId, LocalDate startDate, LocalDate endDate) {
        Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Номер не найден"));
        
        // Бронирования для этого номера в период
        List<Booking> roomBookings = bookingRepository.findByRoomId(roomId).stream()
            .filter(booking -> !booking.getStartDate().isAfter(endDate) && 
                               !booking.getEndDate().isBefore(startDate))
            .toList();
        
        // Расчет занятых дней
        long occupiedDays = roomBookings.stream()
            .mapToLong(booking -> {
                LocalDate effectiveStart = booking.getStartDate().isBefore(startDate) ? 
                    startDate : booking.getStartDate();
                LocalDate effectiveEnd = booking.getEndDate().isAfter(endDate) ? 
                    endDate : booking.getEndDate();
                return java.time.temporal.ChronoUnit.DAYS.between(effectiveStart, effectiveEnd);
            })
            .sum();
        
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        double occupancyRate = totalDays > 0 ? (double) occupiedDays / totalDays : 0.0;
        
        return OccupancyStatsResponse.RoomOccupancyStats.builder()
            .roomId(roomId)
            .roomNumber(room.getNumber())
            .periodStart(startDate)
            .periodEnd(endDate)
            .totalDays((int) totalDays)
            .occupiedDays((int) occupiedDays)
            .occupancyRate(occupancyRate)
            .timesBooked(room.getTimesBooked())
            .build();
    }
    
    /**
     * Ежедневная очистка просроченных PENDING бронирований
     */
    @Scheduled(cron = "0 0 3 * * *") // Каждый день в 3:00
    @Transactional
    public void cleanupExpiredPendingBookings() {
        log.info("Starting cleanup of expired pending bookings");
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusHours(24);
        int deletedCount = bookingRepository.deleteExpiredPendingBookings(cutoffDate.toLocalDate());
        
        if (deletedCount > 0) {
            log.info("Cleaned up {} expired pending bookings", deletedCount);
        }
    }
    
    /**
     * Пересчет статистики загруженности
     */
    @Scheduled(cron = "0 0 1 * * *") // Каждый день в 1:00
    @Transactional
    public void recalculateOccupancyStats() {
        log.info("Starting recalculation of occupancy statistics");
        
        List<Hotel> hotels = hotelRepository.findAll();
        
        for (Hotel hotel : hotels) {
            List<Room> rooms = roomRepository.findByHotelId(hotel.getId());
            
            for (Room room : rooms) {
                // Пересчет times_booked на основе подтвержденных бронирований
                Long confirmedBookings = bookingRepository.findByRoomId(room.getId()).stream()
                    .filter(booking -> booking.getStatus() == Booking.BookingStatus.CONFIRMED)
                    .count();
                
                room.setTimesBooked(confirmedBookings.intValue());
                roomRepository.save(room);
            }
        }
        
        log.info("Occupancy statistics recalculated for {} hotels", hotels.size());
    }
}