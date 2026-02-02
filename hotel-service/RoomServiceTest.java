package com.hotelbooking.hotelservice.service;

import com.hotelbooking.hotelservice.dto.request.AvailabilityRequest;
import com.hotelbooking.hotelservice.dto.response.AvailabilityResponse;
import com.hotelbooking.hotelservice.entity.Hotel;
import com.hotelbooking.hotelservice.entity.Room;
import com.hotelbooking.hotelservice.exception.ResourceNotFoundException;
import com.hotelbooking.hotelservice.repository.BookingRepository;
import com.hotelbooking.hotelservice.repository.HotelRepository;
import com.hotelbooking.hotelservice.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {
    
    @Mock
    private RoomRepository roomRepository;
    
    @Mock
    private HotelRepository hotelRepository;
    
    @Mock
    private BookingRepository bookingRepository;
    
    @Mock
    private IdempotencyService idempotencyService;
    
    @InjectMocks
    private RoomService roomService;
    
    private Hotel testHotel;
    private Room testRoom;
    private AvailabilityRequest testRequest;
    
    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
            .id(1L)
            .name("Test Hotel")
            .address("Test Address")
            .build();
        
        testRoom = Room.builder()
            .id(1L)
            .hotel(testHotel)
            .number("101")
            .type(Room.RoomType.STANDARD)
            .price(100.0)
            .capacity(2)
            .available(true)
            .timesBooked(10)
            .build();
        
        testRequest = AvailabilityRequest.builder()
            .startDate(LocalDate.now().plusDays(7))
            .endDate(LocalDate.now().plusDays(10))
            .build();
    }
    
    @Test
    void checkRoomAvailability_RoomAvailable_ShouldReturnAvailable() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(testRoom));
        when(bookingRepository.findConflictingBookings(any(), any(), any())).thenReturn(java.util.List.of());
        
        AvailabilityResponse response = roomService.checkRoomAvailability(1L, testRequest);
        
        assertNotNull(response);
        assertTrue(response.isAvailable());
        assertEquals(300.0, response.getTotalPrice());
        assertEquals(3, response.getNights());
    }
    
    @Test
    void checkRoomAvailability_RoomNotFound_ShouldThrowException() {
        when(roomRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
            roomService.checkRoomAvailability(1L, testRequest));
    }
    
    @Test
    void checkRoomAvailability_RoomNotAvailable_ShouldReturnNotAvailable() {
        testRoom.setAvailable(false);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(testRoom));
        
        AvailabilityResponse response = roomService.checkRoomAvailability(1L, testRequest);
        
        assertNotNull(response);
        assertFalse(response.isAvailable());
    }
    
    @Test
    void confirmRoomAvailability_ValidRequest_ShouldReturnTrue() {
        when(idempotencyService.getCachedResult(any(), any())).thenReturn(null);
        when(roomRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testRoom));
        when(bookingRepository.findConflictingBookings(any(), any(), any())).thenReturn(java.util.List.of());
        
        boolean result = roomService.confirmRoomAvailability(
            1L, 
            LocalDate.now().plusDays(7), 
            LocalDate.now().plusDays(10), 
            "test-correlation-id");
        
        assertTrue(result);
        verify(bookingRepository, times(1)).save(any());
    }
    
    @Test
    void getRecommendedRooms_ValidRequest_ShouldReturnSortedRooms() {
        Room room1 = Room.builder().id(1L).timesBooked(5).build();
        Room room2 = Room.builder().id(2L).timesBooked(3).build();
        Room room3 = Room.builder().id(3L).timesBooked(7).build();
        
        when(roomRepository.findAvailableRooms(any(), any(), any()))
            .thenReturn(java.util.List.of(room1, room2, room3));
        
        var rooms = roomService.getRecommendedRooms(1L, 
            LocalDate.now().plusDays(7), 
            LocalDate.now().plusDays(10));
        
        assertNotNull(rooms);
        // Проверяем сортировку по timesBooked
        assertEquals(2L, rooms.get(0).getId()); // timesBooked = 3
        assertEquals(1L, rooms.get(1).getId()); // timesBooked = 5
        assertEquals(3L, rooms.get(2).getId()); // timesBooked = 7
    }
}