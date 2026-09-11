package com.flowsync.incident;

import com.flowsync.common.BaseDocument;
import com.flowsync.pipeline.Pipeline.Environment;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("incidents")
public class Incident extends BaseDocument {
    private String pipelineId;
    private String projectId;
    private Environment environment;
    private State state = State.OPEN;
    private String title;
    private int failureCount;
    private String firstFailureRunId;
    private Instant firstOccurredAt;
    private String latestFailureRunId;
    private Instant latestOccurredAt;
    private String resolvedByRunId;
    private String resolvedByUserId;
    private Instant resolvedAt;
    private boolean resolvedAutomatically;
    private String acknowledgedBy;
    private Instant acknowledgedAt;
    private List<Note> notes = new ArrayList<>();

    public enum State { OPEN, ACKNOWLEDGED, RESOLVED }
    public record Note(String authorId, String authorName, String body, Instant createdAt) { }
}
