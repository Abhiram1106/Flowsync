package com.flowsync.alert;
import com.flowsync.pipeline.Pipeline.Environment;
import com.flowsync.run.PipelineStatus;
import java.time.Instant;
public record AlertPayload(String eventType,String projectId,String pipelineId,String pipelineName,String runId,
 PipelineStatus status,String branch,String commitSha,Environment environment,Long durationSeconds,
 String severity,String message,Instant createdAt){}
