# ===================================
# Build Stage
# ===================================
FROM openjdk:17-jdk-slim AS builder

WORKDIR /app

# Установка Maven
RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

# Копируем pom.xml и загружаем зависимости
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml

# Копируем исходный код
COPY api-gateway/src api-gateway/src

# Собираем приложение
RUN cd api-gateway && \
    mvn clean package -DskipTests && \
    mv target/*.jar /app/api-gateway.jar

# ===================================
# Production Stage
# ===================================
FROM openjdk:17-jre-slim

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
COPY --from=builder /app/api-gateway.jar app.jar

# Создаем директории для логов
RUN mkdir -p logs && chown spring:spring logs

# Открываем порт Gateway
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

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