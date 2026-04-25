package com.example.demo.dto.common;

import lombok.*;

/**
 * Standard API response wrapper for all endpoints.
 * Provides consistent structure for success and error responses.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {
    
    /**
     * Indicates if the request was successful.
     */
    private boolean success;
    
    /**
     * Human-readable message describing the response.
     */
    private String message;
    
    /**
     * Response data (generic type).
     */
    private T data;
    
    /**
     * Timestamp of the response.
     */
    @Builder.Default
    private long timestamp = System.currentTimeMillis();
    
    /**
     * Creates a success response with data.
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * Creates a success response without data.
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }
    
    /**
     * Creates an error response.
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
