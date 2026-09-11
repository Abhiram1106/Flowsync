package com.flowsync.run;
import com.flowsync.pipeline.Pipeline.Environment;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import org.bson.Document;
public final class RunDtos {
    private RunDtos(){}
    @Schema(description="Latest persisted execution; no run is represented by hasRun=false and nullable measurements")
    public record LatestStatus(String pipelineId,String pipelineName,PipelineStatus status,String branch,String commitSha,
            Instant startedAt,Instant completedAt,Long durationSeconds,String runId,boolean hasRun){}
    @Schema(description="Run history and detail row, retaining the Doc's runId field")
    public record View(String runId,String pipelineId,String projectId,String externalRunId,PipelineStatus status,
            String rawStatus,String rawConclusion,String branch,String commitSha,String commitMessage,String triggeredBy,
            String runUrl,Environment environment,Instant startedAt,Instant completedAt,Long durationSeconds,
            String failureReason,int attempt,Instant createdAt,Instant updatedAt){
        public static View from(PipelineRun r){
            return new View(r.getId(),r.getPipelineId(),r.getProjectId(),r.getExternalRunId(),r.getStatus(),r.getRawStatus(),
                    r.getRawConclusion(),r.getBranch(),r.getCommitSha(),r.getCommitMessage(),r.getTriggeredBy(),
                    r.getRunUrl(),r.getEnvironment(),r.getStartedAt(),r.getCompletedAt(),r.getDurationSeconds(),
                    r.getFailureReason(),r.getAttempt(),r.getCreatedAt(),r.getUpdatedAt());
        }
    }
    @Schema(description="Structured webhook metadata log; not the GitHub build console")
    public record Log(String id,PipelineRunLog.Level logLevel,String message,Document rawPayload,PipelineStatus status,Instant createdAt){
        public static Log from(PipelineRunLog l){return new Log(l.getId(),l.getLogLevel(),l.getMessage(),l.getRawPayload(),l.getStatus(),l.getCreatedAt());}
    }
    public record Filter(PipelineStatus status,Environment environment,String projectId,String pipelineId,String branch,
            Instant from,Instant to,int page,int size,String sort){}
    public record Counts(long total,long success,long failed,long inProgress,long queued,Instant lastActivityAt){}
}
