package com.hotelbooking.hotelservice.repository;

import com.hotelbooking.hotelservice.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    
    Page<Hotel> findByActiveTrue(Pageable pageable);
    
    List<Hotel> findByCityAndActiveTrue(String city);
    
    List<Hotel> findByCountryAndActiveTrue(String country);
    
    @Query("SELECT h FROM Hotel h WHERE LOWER(h.name) LIKE LOWER(CONCAT('%', :search, '%')) AND h.active = true")
    List<Hotel> searchByName(@Param("search") String search);
    
    @Query("SELECT h FROM Hotel h WHERE h.city = :city AND h.country = :country AND h.active = true")
    List<Hotel> findByCityAndCountry(@Param("city") String city, @Param("country") String country);
    
    @Query("SELECT COUNT(r) FROM Hotel h JOIN h.rooms r WHERE h.id = :hotelId AND r.available = true")
    Long countAvailableRooms(@Param("hotelId") Long hotelId);
    
    @Query("SELECT h FROM Hotel h LEFT JOIN FETCH h.rooms WHERE h.id = :id")
    Optional<Hotel> findByIdWithRooms(@Param("id") Long id);
    
    boolean existsByNameAndCityAndCountry(String name, String city, String country);
}