package com.hotelbooking.bookingservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRecommendationResponse {
    private Long hotelId;
    private List<RecommendedRoom> rooms;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedRoom {
        private Long id;
        private String number;
        private String type;
        private Double price;
        private Integer capacity;
        private Integer timesBooked;
    }
}