# Eureka Server - Service Registry

## Описание
Eureka Server - это сервис регистрации и обнаружения для микросервисной архитектуры. 
Он позволяет микросервисам находить друг друга без необходимости знать конкретные адреса.

## Функциональность
- Регистрация сервисов при их запуске
- Обнаружение сервисов для межсервисного взаимодействия
- Отслеживание состояния сервисов через heartbeat
- Self-preservation mode для стабильности системы
- Health checks и метрики
- Поддержка кластеризации (опционально)

## Запуск

### Локальный запуск (Maven)

```bash
cd eureka-server
mvn spring-boot:run
```

### Запуск с Docker

```bash
docker build -t eureka-server .
docker run -p 8761:8761 eureka-server
```

### Запуск с Docker Compose

```bash
docker-compose up --build
```