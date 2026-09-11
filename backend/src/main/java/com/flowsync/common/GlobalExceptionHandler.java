package com.flowsync.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final Clock clock;
    private final Redactor redactor;

    public GlobalExceptionHandler(Clock clock, Redactor redactor) {
        this.clock = clock;
        this.redactor = redactor;
    }

    @ExceptionHandler(FlowSyncException.class)
    public ResponseEntity<ApiError> application(FlowSyncException exception, HttpServletRequest request) {
        if (exception.errorCode().status().is5xxServerError()) {
            logFailure(exception, request);
        }
        return response(exception.errorCode(), request);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiError> validation(BindException exception, HttpServletRequest request) {
        List<ApiError.FieldError> fields = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiError.FieldError("passwordWithinByteLimit".equals(error.getField()) ? "password" : error.getField(),
                        error.isBindingFailure() ? "Invalid value." :
                                error.getDefaultMessage() == null ? "Invalid value." : error.getDefaultMessage()))
                .distinct().toList();
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                .body(ApiError.of(ErrorCode.VALIDATION_FAILED, fields, request, clock));
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ApiError> parameterValidation(Exception exception, HttpServletRequest request) {
        return response(ErrorCode.VALIDATION_FAILED, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, MissingRequestHeaderException.class})
    public ResponseEntity<ApiError> unreadable(Exception exception, HttpServletRequest request) {
        return response(ErrorCode.INVALID_REQUEST, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> authentication(AuthenticationException exception, HttpServletRequest request) {
        return response(ErrorCode.AUTHENTICATION_REQUIRED, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException exception, HttpServletRequest request) {
        return response(ErrorCode.ACCESS_DENIED, request);
    }

    @ExceptionHandler({DuplicateKeyException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ApiError> conflict(DataAccessException exception, HttpServletRequest request) {
        return response(ErrorCode.RESOURCE_CONFLICT, request);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> database(DataAccessException exception, HttpServletRequest request) {
        logFailure(exception, request);
        return response(ErrorCode.SERVICE_UNAVAILABLE, request);
    }

    @ExceptionHandler(org.springframework.transaction.TransactionException.class)
    public ResponseEntity<ApiError> transaction(org.springframework.transaction.TransactionException exception,
                                                HttpServletRequest request) {
        logFailure(exception, request);
        return response(ErrorCode.SERVICE_UNAVAILABLE, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> missing(NoResourceFoundException exception, HttpServletRequest request) {
        return response(ErrorCode.ENDPOINT_NOT_FOUND, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException exception,
                                         HttpServletRequest request) {
        return response(ErrorCode.METHOD_NOT_ALLOWED, request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> contentType(HttpMediaTypeNotSupportedException exception,
                                               HttpServletRequest request) {
        return response(ErrorCode.UNSUPPORTED_MEDIA_TYPE, request);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> responseType(HttpMediaTypeNotAcceptableException exception,
                                                HttpServletRequest request) {
        return response(ErrorCode.NOT_ACCEPTABLE, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception exception, HttpServletRequest request) {
        logFailure(exception, request);
        return response(ErrorCode.INTERNAL_ERROR, request);
    }

    private ResponseEntity<ApiError> response(ErrorCode code, HttpServletRequest request) {
        return ResponseEntity.status(code.status()).cacheControl(CacheControl.noStore()).body(ApiError.of(code, request, clock));
    }

    private void logFailure(Exception exception, HttpServletRequest request) {
        LOG.error("Request failed; correlationId={}", CorrelationIdFilter.correlationId(request), redactor.safeThrowable(exception));
    }
}
