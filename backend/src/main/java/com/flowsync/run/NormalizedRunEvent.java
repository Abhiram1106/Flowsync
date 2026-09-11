package com.flowsync.run;
import java.time.Instant;
import org.bson.Document;
public record NormalizedRunEvent(String externalRunId,PipelineStatus status,String rawStatus,String rawConclusion,
        String branch,String commitSha,String commitMessage,String triggeredBy,String runUrl,Instant startedAt,
        Instant completedAt,Instant providerUpdatedAt,String failureReason,int attempt,Document redactedPayload){
    @Override public String toString(){return "NormalizedRunEvent[metadata suppressed]";}
}
