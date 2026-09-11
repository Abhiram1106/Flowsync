package com.flowsync.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Schema(description = "Safe error envelope; never includes rejected values or stack traces")
public record ApiError(boolean success, String message, ErrorCode errorCode, Instant timestamp,
                       String path, String correlationId,
                       @JsonInclude(JsonInclude.Include.NON_EMPTY) List<FieldError> fieldErrors) {
    public ApiError {
        fieldErrors = fieldErrors == null ? List.of() : List.copyOf(fieldErrors);
    }

    public record FieldError(String field, String message) { }

    public static ApiError of(ErrorCode code, HttpServletRequest request, Clock clock) {
        return of(code, List.of(), request, clock);
    }

    public static ApiError of(ErrorCode code, List<FieldError> fields,
                              HttpServletRequest request, Clock clock) {
        return new ApiError(false, code.message(), code, clock.instant(), request.getRequestURI(),
                CorrelationIdFilter.correlationId(request), fields);
    }
}
