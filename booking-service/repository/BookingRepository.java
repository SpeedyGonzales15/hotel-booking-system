package com.hotelbooking.bookingservice.repository;

import com.hotelbooking.bookingservice.entity.Booking;
import com.hotelbooking.bookingservice.entity.Booking.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    List<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, BookingStatus status);
    
    Optional<Booking> findByCorrelationId(String correlationId);
    
    @Query("SELECT b FROM Booking b WHERE b.roomId = :roomId " +
           "AND b.status IN (:statuses) " +
           "AND ((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findConflictingBookings(
        @Param("roomId") Long roomId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("statuses") List<BookingStatus> statuses
    );
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.userId = :userId " +
           "AND b.status = 'CONFIRMED' " +
           "AND b.startDate <= CURRENT_DATE " +
           "AND b.endDate >= CURRENT_DATE")
    Long countActiveBookings(@Param("userId") Long userId);
    
    @Query("SELECT b FROM Booking b WHERE b.status = :status " +
           "AND b.createdAt < :cutoffDate")
    List<Booking> findOldPendingBookings(
        @Param("status") BookingStatus status,
        @Param("cutoffDate") LocalDate cutoffDate
    );
    
    boolean existsByCorrelationId(String correlationId);
}