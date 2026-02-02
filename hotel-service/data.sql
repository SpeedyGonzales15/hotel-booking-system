-- Предзаполнение данных для тестирования

-- Отели
INSERT INTO hotels (id, name, address, description, city, country, phone, email, star_rating, total_rooms, active, created_at, updated_at) VALUES
(1, 'Grand Hotel', '123 Main Street', 'Luxury hotel in city center', 'Moscow', 'Russia', '+7 (495) 123-45-67', 'info@grandhotel.ru', 5, 100, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Seaside Resort', '456 Beach Boulevard', 'Beachfront resort with spa', 'Sochi', 'Russia', '+7 (862) 234-56-78', 'info@seasideresort.ru', 4, 80, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Mountain View Lodge', '789 Mountain Road', 'Cozy lodge in the mountains', 'Kazan', 'Russia', '+7 (843) 345-67-89', 'info@mountainview.ru', 3, 50, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Номера для Grand Hotel
INSERT INTO rooms (id, hotel_id, number, type, price, capacity, description, available, times_booked, amenities, floor, view_type, size_sqm, created_at, updated_at, version) VALUES
(1, 1, '101', 'STANDARD', 100.0, 2, 'Standard room with city view', true, 15, 'WiFi, TV, Air conditioning', 1, 'CITY_VIEW', 25.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 1, '102', 'STANDARD', 100.0, 2, 'Standard room', true, 10, 'WiFi, TV, Air conditioning', 1, 'STREET_VIEW', 25.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 1, '201', 'DELUXE', 150.0, 2, 'Deluxe room with balcony', true, 8, 'WiFi, TV, Mini-bar, Air conditioning', 2, 'CITY_VIEW', 30.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(4, 1, '202', 'DELUXE', 150.0, 3, 'Deluxe family room', true, 5, 'WiFi, TV, Mini-bar, Air conditioning', 2, 'GARDEN_VIEW', 35.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(5, 1, '301', 'SUITE', 250.0, 4, 'Luxury suite with living room', true, 3, 'WiFi, TV, Mini-bar, Jacuzzi, Air conditioning', 3, 'PANORAMIC_VIEW', 50.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Номера для Seaside Resort
INSERT INTO rooms (id, hotel_id, number, type, price, capacity, description, available, times_booked, amenities, floor, view_type, size_sqm, created_at, updated_at, version) VALUES
(6, 2, '101', 'STANDARD', 120.0, 2, 'Standard room with sea view', true, 12, 'WiFi, TV, Air conditioning, Balcony', 1, 'SEA_VIEW', 28.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(7, 2, '102', 'STANDARD', 100.0, 2, 'Standard room', true, 18, 'WiFi, TV, Air conditioning', 1, 'GARDEN_VIEW', 25.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(8, 2, '201', 'DELUXE', 180.0, 3, 'Deluxe family room with sea view', true, 7, 'WiFi, TV, Mini-bar, Air conditioning, Balcony', 2, 'SEA_VIEW', 35.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Номера для Mountain View Lodge
INSERT INTO rooms (id, hotel_id, number, type, price, capacity, description, available, times_booked, amenities, floor, view_type, size_sqm, created_at, updated_at, version) VALUES
(9, 3, '101', 'STANDARD', 80.0, 2, 'Cozy standard room', true, 20, 'WiFi, TV, Heating', 1, 'MOUNTAIN_VIEW', 22.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(10, 3, '102', 'STANDARD', 80.0, 2, 'Cozy standard room', true, 15, 'WiFi, TV, Heating', 1, 'FOREST_VIEW', 22.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Примеры бронирований
INSERT INTO bookings (id, room_id, start_date, end_date, status, correlation_id, notes, created_at, confirmed_at, version) VALUES
(1, 1, DATEADD('DAY', 7, CURRENT_DATE), DATEADD('DAY', 10, CURRENT_DATE), 'CONFIRMED', 'corr-001', 'Business trip', DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', -9, CURRENT_TIMESTAMP), 0),
(2, 2, DATEADD('DAY', 15, CURRENT_DATE), DATEADD('DAY', 18, CURRENT_DATE), 'CONFIRMED', 'corr-002', 'Weekend getaway', DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -4, CURRENT_TIMESTAMP), 0),
(3, 6, DATEADD('DAY', 30, CURRENT_DATE), DATEADD('DAY', 35, CURRENT_DATE), 'PENDING', 'corr-003', 'Summer vacation', DATEADD('HOUR', -1, CURRENT_TIMESTAMP), NULL, 0);