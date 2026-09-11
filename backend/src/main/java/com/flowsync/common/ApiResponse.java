package com.flowsync.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Clock;
import java.time.Instant;

@Schema(description = "Standard success envelope")
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {
    public static <T> ApiResponse<T> success(String message, T data, Clock clock) {
        return new ApiResponse<>(true, message, data, clock.instant());
    }
}
