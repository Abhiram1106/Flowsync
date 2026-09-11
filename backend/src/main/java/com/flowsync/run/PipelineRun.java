package com.flowsync.run;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flowsync.common.BaseDocument;
import com.flowsync.pipeline.Pipeline.Environment;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("pipeline_runs")
public class PipelineRun extends BaseDocument {
    private String pipelineId;
    private String projectId;
    private String externalRunId;
    private PipelineStatus status = PipelineStatus.UNKNOWN;
    private String rawStatus;
    private String rawConclusion;
    private String branch;
    private String commitSha;
    private String commitMessage;
    private String triggeredBy;
    private String runUrl;
    private Environment environment;
    private Instant startedAt;
    private Instant completedAt;
    private Long durationSeconds;
    private String failureReason;
    private int attempt = 1;
    private boolean longRunningNotified;
    @JsonIgnore private Instant providerUpdatedAt;
    @JsonIgnore private Instant orderingAt;
    @JsonIgnore private boolean effectsPending;
    @JsonIgnore private List<PendingEffect> pendingEffects = new ArrayList<>();

    @Getter @Setter
    public static class PendingEffect {
        private String effectId;
        private PipelineStatus previousStatus;
        private PipelineStatus status;
        private int attempt;
        private Instant occurredAt;
        private boolean completed;
    }
}
