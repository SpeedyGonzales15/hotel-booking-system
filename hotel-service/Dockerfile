# Build stage
FROM openjdk:17-jdk-slim AS builder

WORKDIR /app

COPY pom.xml .
COPY hotel-service/pom.xml hotel-service/pom.xml

# Copy source code
COPY hotel-service/src hotel-service/src

# Build application
RUN cd hotel-service && \
    mvn clean package -DskipTests && \
    mv target/*.jar /app/hotel-service.jar

# Production stage
FROM openjdk:17-jre-slim

RUN apt-get update && \
    apt-get install -y --no-install-recommends curl tzdata && \
    rm -rf /var/lib/apt/lists/*

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

WORKDIR /app

COPY --from=builder /app/hotel-service.jar app.jar

RUN mkdir -p logs && chown spring:spring logs

EXPOSE 8082

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8082/actuator/health || exit 1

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