package com.hotelbooking.hotelservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;
    
    @Column(nullable = false, length = 20)
    private String number;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RoomType type;
    
    @Column(nullable = false)
    private Double price;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false)
    private boolean available = true;
    
    @Column(name = "times_booked", nullable = false)
    @Builder.Default
    private Integer timesBooked = 0;
    
    @Column(name = "amenities", length = 500)
    private String amenities;
    
    @Column(name = "floor")
    private Integer floor;
    
    @Column(name = "view_type", length = 50)
    private String viewType;
    
    @Column(name = "size_sqm")
    private Double sizeSqm;
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    private Long version;
    
    public enum RoomType {
        STANDARD, DELUXE, SUITE, EXECUTIVE, PRESIDENTIAL
    }
    
    @PrePersist
    @PreUpdate
    private void validateRoom() {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        if (timesBooked < 0) {
            throw new IllegalArgumentException("Times booked cannot be negative");
        }
    }
    
    public void incrementTimesBooked() {
        this.timesBooked++;
    }
}