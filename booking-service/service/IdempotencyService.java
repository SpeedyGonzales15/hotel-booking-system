package com.hotelbooking.bookingservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelbooking.bookingservice.entity.IdempotencyKey;
import com.hotelbooking.bookingservice.repository.IdempotencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Сервис для обеспечения идемпотентности операций
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotencyService {
    
    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * Получение кэшированного ответа по ключу идемпотентности
     */
    public <T> T getCachedResponse(String idempotencyKey, Class<T> responseType) {
        String keyHash = hashKey(idempotencyKey);
        
        return idempotencyRepository.findById(keyHash)
            .map(key -> {
                try {
                    if (key.getExpiresAt().isBefore(LocalDateTime.now())) {
                        // Удаляем просроченный ключ
                        idempotencyRepository.delete(key);
                        return null;
                    }
                    
                    return objectMapper.readValue(key.getResponseBody(), responseType);
                } catch (JsonProcessingException e) {
                    log.error("Error deserializing cached response", e);
                    return null;
                }
            })
            .orElse(null);
    }
    
    /**
     * Кэширование ответа для идемпотентности
     */
    @Transactional
    public void cacheResponse(String idempotencyKey, Object response, int ttlSeconds) {
        try {
            String keyHash = hashKey(idempotencyKey);
            String responseBody = objectMapper.writeValueAsString(response);
            
            IdempotencyKey key = IdempotencyKey.builder()
                .keyHash(keyHash)
                .responseType(response.getClass().getName())
                .responseBody(responseBody)
                .statusCode(HttpStatus.OK.value())
                .expiresAt(LocalDateTime.now().plusSeconds(ttlSeconds))
                .build();
            
            idempotencyRepository.save(key);
            log.debug("Cached response for idempotency key: {}", idempotencyKey);
            
        } catch (JsonProcessingException e) {
            log.error("Error serializing response for caching", e);
        }
    }
    
    /**
     * Кэширование ошибки для идемпотентности
     */
    @Transactional
    public void cacheError(String idempotencyKey, String errorType, String errorMessage, int statusCode, int ttlSeconds) {
        String keyHash = hashKey(idempotencyKey);
        
        IdempotencyKey key = IdempotencyKey.builder()
            .keyHash(keyHash)
            .responseType(errorType)
            .responseBody(errorMessage)
            .statusCode(statusCode)
            .expiresAt(LocalDateTime.now().plusSeconds(ttlSeconds))
            .build();
        
        idempotencyRepository.save(key);
        log.debug("Cached error for idempotency key: {}", idempotencyKey);
    }
    
    /**
     * Хэширование ключа идемпотентности
     */
    private String hashKey(String key) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(key.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    
    /**
     * Очистка просроченных ключей идемпотентности
     */
    @Scheduled(cron = "0 0 2 * * *") // Каждый день в 2:00
    @Transactional
    public void cleanupExpiredKeys() {
        log.info("Cleaning up expired idempotency keys");
        int deleted = idempotencyRepository.deleteExpiredKeys(LocalDateTime.now());
        log.info("Deleted {} expired idempotency keys", deleted);
    }
}