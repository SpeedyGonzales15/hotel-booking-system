package com.hotelbooking.hotelservice.repository;

import com.hotelbooking.hotelservice.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    List<Room> findByHotelId(Long hotelId);
    
    Page<Room> findByHotelId(Long hotelId, Pageable pageable);
    
    List<Room> findByHotelIdAndAvailableTrue(Long hotelId);
    
    Optional<Room> findByHotelIdAndNumber(Long hotelId, String number);
    
    boolean existsByHotelIdAndNumber(Long hotelId, String number);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdWithLock(@Param("id") Long id);
    
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND r.available = true " +
           "AND r.id NOT IN (" +
           "    SELECT b.room.id FROM Booking b " +
           "    WHERE b.room.hotel.id = :hotelId " +
           "    AND b.status IN ('CONFIRMED', 'PENDING') " +
           "    AND NOT (b.endDate <= :startDate OR b.startDate >= :endDate)" +
           ") " +
           "ORDER BY r.timesBooked ASC, r.id ASC")
    List<Room> findAvailableRooms(
        @Param("hotelId") Long hotelId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT r FROM Room r WHERE r.id = :roomId AND r.available = true " +
           "AND r.id NOT IN (" +
           "    SELECT b.room.id FROM Booking b " +
           "    WHERE b.room.id = :roomId " +
           "    AND b.status IN ('CONFIRMED', 'PENDING') " +
           "    AND NOT (b.endDate <= :startDate OR b.startDate >= :endDate)" +
           ")")
    Optional<Room> findAvailableRoomById(
        @Param("roomId") Long roomId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId " +
           "ORDER BY r.timesBooked ASC, r.id ASC")
    List<Room> findRoomsSortedByOccupancy(@Param("hotelId") Long hotelId);
    
    @Query("SELECT AVG(r.timesBooked) FROM Room r WHERE r.hotel.id = :hotelId")
    Double getAverageOccupancy(@Param("hotelId") Long hotelId);
    
    @Query("SELECT COUNT(r) FROM Room r WHERE r.hotel.id = :hotelId AND r.available = true")
    Long countAvailableRoomsByHotel(@Param("hotelId") Long hotelId);
}