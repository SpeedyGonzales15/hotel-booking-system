package com.hotelbooking.apigateway.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    private int status;
    private String error;
    private String message;
    private String path;
    private String correlationId;
    
    public static ErrorResponseBuilder builder() {
        return new ErrorResponseBuilder()
            .timestamp(LocalDateTime.now());
    }
    
    public HttpStatus getStatus() {
        return HttpStatus.valueOf(status);
    }
    
    public void setStatus(HttpStatus status) {
        this.status = status.value();
    }
}