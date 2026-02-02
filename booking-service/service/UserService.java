package com.hotelbooking.bookingservice.service;

import com.hotelbooking.bookingservice.dto.request.UserRequest;
import com.hotelbooking.bookingservice.dto.response.UserResponse;
import com.hotelbooking.bookingservice.entity.User;
import com.hotelbooking.bookingservice.entity.User.Role;
import com.hotelbooking.bookingservice.exception.ResourceNotFoundException;
import com.hotelbooking.bookingservice.exception.UserException;
import com.hotelbooking.bookingservice.mapper.UserMapper;
import com.hotelbooking.bookingservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Создание нового пользователя
     */
    @Transactional
    public UserResponse createUser(UserRequest request) {
        // Проверка уникальности имени пользователя
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserException("Имя пользователя уже занято");
        }
        
        // Проверка уникальности email
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserException("Email уже используется");
            }
        }
        
        // Хэширование пароля
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        
        // Создание пользователя
        User user = User.builder()
            .username(request.getUsername())
            .password(encodedPassword)
            .email(request.getEmail())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .phone(request.getPhone())
            .role(request.getRole() != null ? request.getRole() : Role.USER)
            .enabled(true)
            .build();
        
        user = userRepository.save(user);
        log.info("User created: {}", user.getUsername());
        
        return userMapper.toResponse(user);
    }
    
    /**
     * Получение пользователя по ID
     */
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
        return userMapper.toResponse(user);
    }
    
    /**
     * Получение пользователя по имени
     */
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
        return userMapper.toResponse(user);
    }
    
    /**
     * Получение всех пользователей с пагинацией
     */
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(userMapper::toResponse);
    }
    
    /**
     * Обновление пользователя
     */
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
        
        // Проверка уникальности email
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw new UserException("Email уже используется другим пользователем");
            }
            user.setEmail(request.getEmail());
        }
        
        // Обновление пароля если предоставлен
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        // Обновление остальных полей
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        
        user = userRepository.save(user);
        log.info("User updated: {}", user.getUsername());
        
        return userMapper.toResponse(user);
    }
    
    /**
     * Удаление пользователя
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Пользователь не найден");
        }
        
        userRepository.deleteById(id);
        log.info("User deleted: {}", id);
    }
    
    /**
     * Проверка существования пользователя
     */
    public boolean userExists(Long id) {
        return userRepository.existsById(id);
    }
    
    /**
     * Загрузка пользователя по имени для Spring Security
     */
    public User loadUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}