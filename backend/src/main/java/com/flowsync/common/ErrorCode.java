package com.flowsync.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "The request could not be read. Check its format."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Check the highlighted fields."),
    INVALID_PAGINATION(HttpStatus.BAD_REQUEST, "Page must be nonnegative and size must be between 1 and 100."),
    INVALID_FILTER(HttpStatus.BAD_REQUEST, "One or more filters are invalid."),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "Sign in to continue."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Your session is invalid. Please sign in again."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "Your session has expired. Please sign in again."),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Your session could not be renewed. Please sign in again."),
    ACCOUNT_DISABLED(HttpStatus.UNAUTHORIZED, "This account cannot access FlowSync."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "You do not have permission for this action."),
    REGISTRATION_REJECTED(HttpStatus.CONFLICT, "An account could not be created with these details."),
    PROJECT_NOT_FOUND(HttpStatus.NOT_FOUND, "Project not found."),
    PIPELINE_NOT_FOUND(HttpStatus.NOT_FOUND, "Pipeline not found."),
    RUN_NOT_FOUND(HttpStatus.NOT_FOUND, "Run not found."),
    INCIDENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Incident not found."),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Notification not found."),
    WEBHOOK_DELIVERY_NOT_FOUND(HttpStatus.NOT_FOUND, "Webhook delivery not found."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found."),
    ENDPOINT_NOT_FOUND(HttpStatus.NOT_FOUND, "Endpoint not found."),
    RESOURCE_CONFLICT(HttpStatus.CONFLICT, "This change conflicts with existing data."),
    PROJECT_INACTIVE(HttpStatus.CONFLICT, "This project is inactive."),
    PIPELINE_INACTIVE(HttpStatus.CONFLICT, "This pipeline is inactive."),
    INVALID_INCIDENT_TRANSITION(HttpStatus.CONFLICT, "This incident transition is not allowed."),
    LAST_ADMIN_REQUIRED(HttpStatus.CONFLICT, "At least one enabled administrator must remain."),
    SELF_ADMIN_CHANGE_FORBIDDEN(HttpStatus.CONFLICT, "You cannot disable or demote your own account."),
    WEBHOOK_MALFORMED(HttpStatus.BAD_REQUEST, "The webhook headers or payload are invalid."),
    PIPELINE_NOT_REGISTERED(HttpStatus.NOT_FOUND, "No registered pipeline matches this event."),
    PIPELINE_AMBIGUOUS(HttpStatus.CONFLICT, "The event does not identify a unique pipeline."),
    WEBHOOK_SIGNATURE_INVALID(HttpStatus.UNAUTHORIZED, "Webhook signature verification failed."),
    INGEST_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "The ingestion token is invalid."),
    WS_TICKET_INVALID(HttpStatus.UNAUTHORIZED, "The WebSocket ticket is invalid or expired."),
    SUBSCRIPTION_FORBIDDEN(HttpStatus.FORBIDDEN, "This subscription is not permitted."),
    SUBSCRIPTION_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "The subscription limit has been reached."),
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Please wait and retry."),
    REQUEST_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "The request exceeds the permitted size."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "This method is not supported for the endpoint."),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Send a supported content type."),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE, "The requested response format is not available."),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "FlowSync is temporarily unavailable."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() { return status; }
    public String message() { return message; }
}
