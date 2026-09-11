package com.flowsync.run;

public enum PipelineStatus {
    QUEUED, IN_PROGRESS, SUCCESS, FAILED, CANCELLED, SKIPPED, UNKNOWN;

    public boolean terminal() {
        return this == SUCCESS || this == FAILED || this == CANCELLED || this == SKIPPED;
    }
    public boolean analyticsCompleted() { return this == SUCCESS || this == FAILED; }
}
