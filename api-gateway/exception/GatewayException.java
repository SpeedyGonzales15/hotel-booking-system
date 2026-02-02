package com.hotelbooking.apigateway.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GatewayException extends RuntimeException {
    private final HttpStatus status;
    private final String error;
    
    public GatewayException(HttpStatus status, String error, String message) {
        super(message);
        this.status = status;
        this.error = error;
    }
    
    public GatewayException(HttpStatus status, String error, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.error = error;
    }
}