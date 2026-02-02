package com.hotelbooking.apigateway.util;

public class Constants {
    
    // HTTP Headers
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_NAME = "X-User-Name";
    public static final String HEADER_USER_ROLE = "X-User-Role";
    public static final String HEADER_GATEWAY_ROUTE = "X-Gateway-Route";
    
    // JWT Constants
    public static final String JWT_PREFIX = "Bearer ";
    public static final String JWT_CLAIM_ROLE = "role";
    public static final String JWT_CLAIM_USER_ID = "userId";
    
    // Roles
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    
    // Service Names
    public static final String SERVICE_BOOKING = "BOOKING-SERVICE";
    public static final String SERVICE_HOTEL = "HOTEL-SERVICE";
    public static final String SERVICE_EUREKA = "EUREKA-SERVER";
    
    // Paths
    public static final String PATH_API_BOOKINGS = "/api/bookings";
    public static final String PATH_API_HOTELS = "/api/hotels";
    public static final String PATH_ACTUATOR = "/actuator";
    public static final String PATH_FALLBACK = "/fallback";
    
    // Timeouts
    public static final int DEFAULT_TIMEOUT_MS = 5000;
    public static final int RATE_LIMIT_DEFAULT = 100;
    public static final int RATE_LIMIT_DURATION = 3600;
    
    private Constants() {
        // Utility class
    }
}