-- Предзаполнение данных для тестирования

-- Пользователи
INSERT INTO users (id, username, password, email, first_name, last_name, phone, role, enabled, created_at, updated_at) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVwUiW', 'admin@hotel.com', 'Admin', 'User', '+1234567890', 'ADMIN', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'john_doe', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVwUiW', 'john@example.com', 'John', 'Doe', '+1234567891', 'USER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'jane_smith', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVwUiW', 'jane@example.com', 'Jane', 'Smith', '+1234567892', 'USER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Бронирования (примеры)
INSERT INTO bookings (id, user_id, room_id, hotel_id, start_date, end_date, status, total_price, correlation_id, notes, created_at, confirmed_at) VALUES
(1, 2, 101, 1, DATEADD('DAY', 7, CURRENT_DATE), DATEADD('DAY', 10, CURRENT_DATE), 'CONFIRMED', 300.0, 'corr-001', 'Номер с видом на море', DATEADD('HOUR', -48, CURRENT_TIMESTAMP), DATEADD('HOUR', -47, CURRENT_TIMESTAMP)),
(2, 2, 102, 1, DATEADD('DAY', 14, CURRENT_DATE), DATEADD('DAY', 16, CURRENT_DATE), 'CONFIRMED', 200.0, 'corr-002', 'Угловой номер', DATEADD('HOUR', -24, CURRENT_TIMESTAMP), DATEADD('HOUR', -23, CURRENT_TIMESTAMP)),
(3, 3, 201, 2, DATEADD('DAY', 30, CURRENT_DATE), DATEADD('DAY', 35, CURRENT_DATE), 'PENDING', 500.0, 'corr-003', 'Люкс номер', DATEADD('HOUR', -1, CURRENT_TIMESTAMP), NULL);