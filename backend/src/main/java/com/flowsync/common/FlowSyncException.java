package com.flowsync.common;

import java.util.Objects;

public class FlowSyncException extends RuntimeException {
    private final ErrorCode errorCode;

    public FlowSyncException(ErrorCode errorCode) {
        super(Objects.requireNonNull(errorCode).message());
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
