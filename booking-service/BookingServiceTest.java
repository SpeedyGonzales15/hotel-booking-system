package com.hotelbooking.bookingservice.service;

import com.hotelbooking.bookingservice.client.HotelServiceClient;
import com.hotelbooking.bookingservice.dto.request.BookingRequest;
import com.hotelbooking.bookingservice.dto.response.BookingResponse;
import com.hotelbooking.bookingservice.entity.Booking;
import com.hotelbooking.bookingservice.entity.User;
import com.hotelbooking.bookingservice.exception.BookingException;
import com.hotelbooking.bookingservice.repository.BookingRepository;
import com.hotelbooking.bookingservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    
    @Mock
    private BookingRepository bookingRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private HotelServiceClient hotelServiceClient;
    
    @Mock
    private SagaOrchestrator sagaOrchestrator;
    
    @Mock
    private IdempotencyService idempotencyService;
    
    @InjectMocks
    private BookingService bookingService;
    
    private User testUser;
    private Booking testBooking;
    private BookingRequest testRequest;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .username("testuser")
            .password("password")
            .role(User.Role.USER)
            .build();
        
        testBooking = Booking.builder()
            .id(1L)
            .user(testUser)
            .roomId(101L)
            .hotelId(1L)
            .startDate(LocalDate.now().plusDays(7))
            .endDate(LocalDate.now().plusDays(10))
            .status(Booking.BookingStatus.CONFIRMED)
            .totalPrice(300.0)
            .build();
        
        testRequest = BookingRequest.builder()
            .roomId(101L)
            .startDate(LocalDate.now().plusDays(7))
            .endDate(LocalDate.now().plusDays(10))
            .autoSelect(false)
            .build();
    }
    
    @Test
    void createBooking_ValidRequest_ShouldReturnBooking() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(sagaOrchestrator.executeBookingSaga(any(Booking.class))).thenReturn(testBooking);
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);
        
        BookingResponse response = bookingService.createBooking(testRequest, 1L, null);
        
        assertNotNull(response);
        assertEquals(testBooking.getId(), response.getId());
        verify(bookingRepository, times(2)).save(any(Booking.class));
    }
    
    @Test
    void createBooking_InvalidDates_ShouldThrowException() {
        testRequest.setStartDate(LocalDate.now().plusDays(10));
        testRequest.setEndDate(LocalDate.now().plusDays(7));
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        
        assertThrows(BookingException.class, () -> 
            bookingService.createBooking(testRequest, 1L, null));
    }
    
    @Test
    void getUserBookings_ValidUserId_ShouldReturnBookings() {
        Page<Booking> bookingPage = new PageImpl<>(List.of(testBooking));
        when(bookingRepository.findByUserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
            .thenReturn(bookingPage);
        
        Page<BookingResponse> response = bookingService.getUserBookings(1L, Pageable.unpaged());
        
        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
    }
    
    @Test
    void cancelBooking_ValidBooking_ShouldCancel() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);
        
        BookingResponse response = bookingService.cancelBooking(1L, 1L);
        
        assertNotNull(response);
        assertEquals(Booking.BookingStatus.CANCELLED, response.getStatus());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }
    
    @Test
    void cancelBooking_NotOwner_ShouldThrowException() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        
        assertThrows(BookingException.class, () -> 
            bookingService.cancelBooking(1L, 2L));
    }
}