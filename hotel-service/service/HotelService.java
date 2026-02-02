package com.hotelbooking.hotelservice.service;

import com.hotelbooking.hotelservice.dto.request.HotelRequest;
import com.hotelbooking.hotelservice.dto.response.HotelResponse;
import com.hotelbooking.hotelservice.entity.Hotel;
import com.hotelbooking.hotelservice.exception.ResourceNotFoundException;
import com.hotelbooking.hotelservice.mapper.HotelMapper;
import com.hotelbooking.hotelservice.repository.HotelRepository;
import com.hotelbooking.hotelservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelService {
    
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final HotelMapper hotelMapper;
    
    /**
     * Создание нового отеля
     */
    @Transactional
    @CacheEvict(value = "hotels", allEntries = true)
    public HotelResponse createHotel(HotelRequest request) {
        log.info("Creating new hotel: {}", request.getName());
        
        // Проверка уникальности отеля
        if (hotelRepository.existsByNameAndCityAndCountry(
            request.getName(), request.getCity(), request.getCountry())) {
            throw new IllegalArgumentException("Отель с таким названием уже существует в этом городе и стране");
        }
        
        Hotel hotel = hotelMapper.toEntity(request);
        hotel = hotelRepository.save(hotel);
        
        log.info("Hotel created with id: {}", hotel.getId());
        return hotelMapper.toResponse(hotel);
    }
    
    /**
     * Получение отеля по ID
     */
    @Cacheable(value = "hotels", key = "#id")
    public HotelResponse getHotelById(Long id) {
        log.debug("Getting hotel by id: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
        
        HotelResponse response = hotelMapper.toResponse(hotel);
        
        // Рассчитываем количество доступных номеров
        Long availableRooms = roomRepository.countAvailableRoomsByHotel(id);
        response.setAvailableRooms(availableRooms != null ? availableRooms.intValue() : 0);
        
        return response;
    }
    
    /**
     * Получение всех активных отелей с пагинацией
     */
    @Cacheable(value = "hotels", key = "'all-active-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<HotelResponse> getAllHotels(Pageable pageable) {
        log.debug("Getting all active hotels, page: {}, size: {}", 
            pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Hotel> hotels = hotelRepository.findByActiveTrue(pageable);
        
        return hotels.map(hotel -> {
            HotelResponse response = hotelMapper.toResponse(hotel);
            
            Long availableRooms = roomRepository.countAvailableRoomsByHotel(hotel.getId());
            response.setAvailableRooms(availableRooms != null ? availableRooms.intValue() : 0);
            
            return response;
        });
    }
    
    /**
     * Поиск отелей по городу
     */
    @Cacheable(value = "hotels", key = "'city-' + #city")
    public List<HotelResponse> getHotelsByCity(String city) {
        log.debug("Getting hotels by city: {}", city);
        
        List<Hotel> hotels = hotelRepository.findByCityAndActiveTrue(city);
        return hotels.stream()
            .map(hotelMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Поиск отелей по стране
     */
    @Cacheable(value = "hotels", key = "'country-' + #country")
    public List<HotelResponse> getHotelsByCountry(String country) {
        log.debug("Getting hotels by country: {}", country);
        
        List<Hotel> hotels = hotelRepository.findByCountryAndActiveTrue(country);
        return hotels.stream()
            .map(hotelMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Поиск отелей по названию
     */
    @Cacheable(value = "hotels", key = "'search-' + #search")
    public List<HotelResponse> searchHotels(String search) {
        log.debug("Searching hotels: {}", search);
        
        List<Hotel> hotels = hotelRepository.searchByName(search);
        return hotels.stream()
            .map(hotelMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Обновление отеля
     */
    @Transactional
    @CacheEvict(value = "hotels", key = "#id")
    public HotelResponse updateHotel(Long id, HotelRequest request) {
        log.info("Updating hotel: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
        
        hotelMapper.updateEntity(request, hotel);
        hotel = hotelRepository.save(hotel);
        
        log.info("Hotel updated: {}", id);
        return hotelMapper.toResponse(hotel);
    }
    
    /**
     * Удаление отеля (мягкое удаление - деактивация)
     */
    @Transactional
    @CacheEvict(value = "hotels", key = "#id")
    public void deleteHotel(Long id) {
        log.info("Deactivating hotel: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
        
        hotel.setActive(false);
        hotelRepository.save(hotel);
        
        log.info("Hotel deactivated: {}", id);
    }
    
    /**
     * Активация отеля
     */
    @Transactional
    @CacheEvict(value = "hotels", key = "#id")
    public void activateHotel(Long id) {
        log.info("Activating hotel: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
        
        hotel.setActive(true);
        hotelRepository.save(hotel);
        
        log.info("Hotel activated: {}", id);
    }
    
    /**
     * Получение отеля с комнатами (для внутреннего использования)
     */
    public Hotel getHotelWithRooms(Long id) {
        return hotelRepository.findByIdWithRooms(id)
            .orElseThrow(() -> new ResourceNotFoundException("Отель не найден"));
    }
}