package com.hotelbooking.hotelservice.service;

import com.hotelbooking.hotelservice.entity.Room;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Сервис для реализации алгоритма равномерного распределения загрузки номеров
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    /**
     * Применение алгоритма равномерного распределения загрузки
     * Сортировка по times_booked в порядке возрастания
     * При равенстве times_booked - сортировка по ID
     */
    public List<Room> applyLoadBalancing(List<Room> rooms) {
        log.debug("Applying load balancing algorithm to {} rooms", rooms.size());
        
        return rooms.stream()
            .sorted(Comparator
                .comparingInt(Room::getTimesBooked)
                .thenComparing(Room::getId))
            .toList();
    }
    
    /**
     * Получение наиболее свободного номера (с минимальным times_booked)
     */
    public Room getMostAvailableRoom(List<Room> rooms) {
        if (rooms.isEmpty()) {
            return null;
        }
        
        return applyLoadBalancing(rooms).get(0);
    }
    
    /**
     * Рассчет оптимального распределения для группы бронирований
     */
    public List<Room> distributeBookings(List<Room> availableRooms, int numberOfBookings) {
        List<Room> sortedRooms = applyLoadBalancing(availableRooms);
        
        // Простое распределение: последовательное назначение номеров
        // В реальной системе может быть более сложная логика
        return sortedRooms.stream()
            .limit(Math.min(numberOfBookings, sortedRooms.size()))
            .toList();
    }
    
    /**
     * Получение статистики распределения
     */
    public String getDistributionStatistics(List<Room> rooms) {
        if (rooms.isEmpty()) {
            return "No rooms available";
        }
        
        int minBookings = rooms.stream()
            .mapToInt(Room::getTimesBooked)
            .min()
            .orElse(0);
        
        int maxBookings = rooms.stream()
            .mapToInt(Room::getTimesBooked)
            .max()
            .orElse(0);
        
        double avgBookings = rooms.stream()
            .mapToInt(Room::getTimesBooked)
            .average()
            .orElse(0.0);
        
        long underutilized = rooms.stream()
            .filter(room -> room.getTimesBooked() < avgBookings)
            .count();
        
        return String.format(
            "Distribution: Min=%d, Max=%d, Avg=%.2f, Underutilized=%d/%d",
            minBookings, maxBookings, avgBookings, underutilized, rooms.size()
        );
    }
}