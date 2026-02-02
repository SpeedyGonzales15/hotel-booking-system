# Система бронирования отелей (Hotel Booking System)

## Описание проекта

Проект представляет собой распределённую систему бронирования отелей, построенную на микросервисной архитектуре с использованием Spring Boot и Spring Cloud. Система обеспечивает безопасную аутентификацию, управление отелями и бронированиями с поддержкой двухшагового подтверждения транзакций.

## Архитектура

Система состоит из следующих компонентов:

Eureka Server (порт 8761) - Сервис регистрации и обнаружения

API Gateway (порт 8080) - Единая точка входа для всех запросов

Booking Service (порт 8081) - Управление бронированиями и пользователями

Hotel Service (порт 8082) - Управление отелями и номерами

## Требования

Java 17+

Maven 3.8+

Docker (опционально, для контейнеризации)

## Быстрый старт

### Вариант 1: Запуск через Maven
```bash
git clone <repository-url>
cd hotel-booking-system
```

#### Собрать все модули
```bash
mvn clean package
```

#### Запустить сервисы в порядке:
1. Eureka Server
```bash
cd eureka-server
mvn spring-boot:run
```

2. Hotel Service (в новом терминале)
```bash 
cd ../hotel-service
mvn spring-boot:run
```

3. Booking Service (в новом терминале)
```bash
cd ../booking-service
mvn spring-boot:run
```

4. API Gateway (в новом терминале)
```bash
cd ../api-gateway
mvn spring-boot:run
```

### Вариант 2: Запуск через Docker Compose
```bash
docker-compose up --build
```

Остановить все сервисы
```bash
docker-compose down
```

## Эндпойнты API
API Gateway (http://localhost:8080)
Все запросы проходят через Gateway, который маршрутизирует их к соответствующим сервисам.

Аутентификация
Регистрация пользователя
```bash 
POST /api/bookings/users/register
Content-Type: application/json


{
  "username": "user1",
  "password": "password123",
  "email": "user1@example.com"
}
```

Авторизация (получение JWT токена)
```bash
POST /api/bookings/users/auth
Content-Type: application/json

{
  "username": "user1",
  "password": "password123"
}
Ответ:

json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer"
}
```

Использование токена
Добавьте заголовок в последующие запросы:
```bash
Authorization: Bearer <your-jwt-token>
Booking Service
```

Создание бронирования
```bash
POST /api/bookings/bookings
Authorization: Bearer <token>
Content-Type: application/json

{
  "roomId": 1,
  "startDate": "2024-01-15",
  "endDate": "2024-01-20",
  "autoSelect": false
}
```
Автоподбор номера
```bash
POST /api/bookings/bookings
Authorization: Bearer <token>
Content-Type: application/json

{
  "hotelId": 1,
  "startDate": "2024-01-15",
  "endDate": "2024-01-20",
  "autoSelect": true
}
```

Получение истории бронирований пользователя

```bash
GET /api/bookings/bookings
Authorization: Bearer <token>
```

Получение конкретного бронирования

```bash
GET /api/bookings/bookings/{id}
Authorization: Bearer <token>
```

Отмена бронирования
```bash
DELETE /api/bookings/bookings/{id}
Authorization: Bearer <token>
```

Административные операции с пользователями

```bash
# Создание пользователя (ADMIN only)
POST /api/bookings/users
Authorization: Bearer <admin-token>

# Обновление пользователя (ADMIN only)
PATCH /api/bookings/users/{id}
Authorization: Bearer <admin-token>

# Удаление пользователя (ADMIN only)
DELETE /api/bookings/users/{id}
Authorization: Bearer <admin-token>
```

Hotel Service

Получение списка отелей
```bash 
GET /api/hotels/hotels
Authorization: Bearer <token>
```

Получение свободных номеров
```bash
GET /api/hotels/rooms/available
Authorization: Bearer <token>
Params: startDate=2024-01-15&endDate=2024-01-20
```

Получение рекомендованных номеров
```bash 
GET /api/hotels/rooms/recommend
Authorization: Bearer <token>
Params: hotelId=1&startDate=2024-01-15&endDate=2024-01-20
```

Административные операции (ADMIN only)

Создание отеля
```bash
POST /api/hotels/hotels
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "name": "Grand Hotel",
  "address": "123 Main Street",
  "description": "Luxury hotel in city center"
}
```

Создание номера
```bash
POST /api/hotels/rooms
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "hotelId": 1,
  "roomNumber": "101",
  "roomType": "STANDARD",
  "price": 100.00,
  "capacity": 2
}
```

Получение статистики загруженности
```bash
GET /api/hotels/rooms/occupancy
Authorization: Bearer <admin-token>
Params: hotelId=1&startDate=2024-01-01&endDate=2024-01-31
```

Предустановленные данные
При запуске система автоматически создаёт:

Пользователи
admin (пароль: admin123) - роль ADMIN

user1 (пароль: user123) - роль USER

user2 (пароль: user123) - роль USER

Отели и номера
Grand Hotel (3 номера типа STANDARD)

Seaside Resort (3 номера типа DELUXE)

City View Hotel (4 номера разных типов)

Алгоритмы
Планирование занятости номеров
Система реализует алгоритм равномерного распределения загрузки:

При автоподборе номера выбираются свободные номера

Номера сортируются по возрастанию поля times_booked (количество бронирований)

При равенстве times_booked сортировка по ID

Выбирается первый доступный номер из отсортированного списка

Двухшаговая транзакция бронирования
Шаг 1: Booking Service создаёт бронирование со статусом PENDING

Шаг 2: Booking Service вызывает Hotel Service для подтверждения доступности

Результат:

При успехе: статус меняется на CONFIRMED

При ошибке: выполняется компенсация, статус меняется на CANCELLED

Идемпотентность
Все операции бронирования идемпотентны благодаря:

Корреляционным ID (X-Correlation-ID в заголовках)

Проверке на дубликаты на основе bookingId + userId + dates

Механизму повторных попыток с экспоненциальной задержкой

Тестирование
Запуск тестов
bash
```bash
# Запустить все тесты
mvn test

# Запустить тесты конкретного модуля
cd booking-service
mvn test

# Запустить с отчётом о покрытии
mvn test jacoco:report
```

Тестовые сценарии

Позитивные сценарии:
Успешное создание бронирования

Автоподбор номера

Отмена бронирования

Получение истории бронирований

Равномерное распределение номеров при многократном бронировании

Негативные сценарии:
Бронирование занятого номера (ожидается 409 Conflict)

Бронирование с некорректными датами

Доступ к чужим бронированиям (ожидается 403 Forbidden)

Истечение времени ожидания при подтверждении

Ошибка сети между сервисами

Интеграционные тесты:
Полный цикл саги (PENDING → CONFIRMED)

Сценарий с компенсацией (PENDING → CANCELLED)

Параллельные бронирования одного номера

Тестирование через API
Swagger UI
После запуска откройте в браузере:

Booking Service: http://localhost:8081/swagger-ui.html

Hotel Service: http://localhost:8082/swagger-ui.html

Примеры curl-запросов
```bash
# 1. Авторизация
curl -X POST http://localhost:8080/api/bookings/users/auth \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"user123"}'

# Сохраните токен из ответа
TOKEN="Bearer <your-token>"

# 2. Получение списка отелей
curl -X GET http://localhost:8080/api/hotels/hotels \
  -H "Authorization: $TOKEN"

# 3. Бронирование номера
curl -X POST http://localhost:8080/api/bookings/bookings \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"roomId": 1, "startDate": "2024-01-15", "endDate": "2024-01-20", "autoSelect": false}'

# 4. Проверка истории бронирований
curl -X GET http://localhost:8080/api/bookings/bookings \
  -H "Authorization: $TOKEN"
```

Мониторинг
Eureka Dashboard
URL: http://localhost:8761

Показывает зарегистрированные сервисы и их статус

Health Check
Каждый сервис предоставляет эндпойнты:

/actuator/health - статус сервиса

/actuator/info - информация о версии

/actuator/metrics - метрики приложения

Логирование
Система использует структурированное логирование:

Корреляция запросов через X-Correlation-ID

Логирование ключевых событий (создание, подтверждение, отмена бронирования)

Логирование ошибок с контекстом

Уровень логирования можно настроить через переменные окружения:

bash
export LOGGING_LEVEL_ROOT=INFO
export LOGGING_LEVEL_COM_HOTELBOOKING=DEBUG
Конфигурация
Основные настройки
yaml
# Настройки JWT
jwt:
  secret: "your-secret-key-change-in-production"
  expiration: 3600 # в секундах (1 час)

# Настройки ретраев
resilience4j:
  retry:
    instances:
      hotelService:
        max-attempts: 3
        wait-duration: 1000ms
        enable-exponential-backoff: true

# Circuit Breaker
circuitbreaker:
  instances:
    hotelService:
      sliding-window-size: 10
      failure-rate-threshold: 50
      wait-duration-in-open-state: 10s
Базы данных
Каждый сервис использует in-memory H2 базу данных:

Booking Service: jdbc:h2:mem:bookingdb

Hotel Service: jdbc:h2:mem:hoteldb

Console доступна по: http://localhost:8081/h2-console (для Booking Service)