# ===================================
# Build Stage
# ===================================
FROM openjdk:17-jdk-slim AS builder

WORKDIR /app

# Копируем pom.xml и загружаем зависимости
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/pom.xml

# Копируем исходный код
COPY eureka-server/src eureka-server/src

# Собираем приложение
RUN cd eureka-server && \
    ../mvnw clean package -DskipTests && \
    mv target/*.jar /app/eureka-server.jar

# ===================================
# Production Stage
# ===================================
FROM openjdk:17-jdk-slim

# Установка необходимых утилит для production
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
    curl \
    tzdata \
    && rm -rf /var/lib/apt/lists/*

# Настройка времени
ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# Создание пользователя для безопасности
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

WORKDIR /app

# Копируем собранный JAR файл
COPY --from=builder /app/eureka-server.jar app.jar

# Создаем директории для логов
RUN mkdir -p logs && chown spring:spring logs

# Открываем порт Eureka
EXPOSE 8761

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8761/actuator/health || exit 1

# Команда запуска с оптимизациями для production
ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:+HeapDumpOnOutOfMemoryError", \
    "-XX:HeapDumpPath=/app/logs/heapdump.hprof", \
    "-Dlogging.file.name=/app/logs/application.log", \
    "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-default}", \
    "-jar", \
    "/app/app.jar"]