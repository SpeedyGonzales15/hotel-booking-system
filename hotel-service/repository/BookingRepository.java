package com.hotelbooking.hotelservice.repository;

import com.hotelbooking.hotelservice.entity.Booking;
import com.hotelbooking.hotelservice.entity.Booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByRoomId(Long roomId);
    
    List<Booking> findByRoomIdAndStatus(Long roomId, BookingStatus status);
    
    Optional<Booking> findByCorrelationId(String correlationId);
    
    boolean existsByCorrelationId(String correlationId);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdWithLock(@Param("id") Long id);
    
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status IN ('CONFIRMED', 'PENDING') " +
           "AND NOT (b.endDate <= :startDate OR b.startDate >= :endDate)")
    List<Booking> findConflictingBookings(
        @Param("roomId") Long roomId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status = 'CONFIRMED' " +
           "AND b.startDate <= CURRENT_DATE " +
           "AND b.endDate >= CURRENT_DATE")
    Long countActiveBookings(@Param("roomId") Long roomId);
    
    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' " +
           "AND b.createdAt < :cutoffDate")
    List<Booking> findExpiredPendingBookings(@Param("cutoffDate") LocalDate cutoffDate);
    
    @Modifying
    @Query("DELETE FROM Booking b WHERE b.status = 'PENDING' " +
           "AND b.createdAt < :cutoffDate")
    int deleteExpiredPendingBookings(@Param("cutoffDate") LocalDate cutoffDate);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.hotel.id = :hotelId " +
           "AND b.status = 'CONFIRMED' " +
           "AND b.startDate >= :startDate " +
           "AND b.endDate <= :endDate")
    Long countBookingsInPeriod(
        @Param("hotelId") Long hotelId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}