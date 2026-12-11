package com.mehraab.ecommerce.dto.response.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Standard success envelope. */
@Schema(description = "Standard success envelope")
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, null, data, Instant.now());
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }

    public static ApiResponse<Void> message(String message) {
        return new ApiResponse<>(true, message, null, Instant.now());
    }
}
