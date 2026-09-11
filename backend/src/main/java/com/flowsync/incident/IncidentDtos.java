package com.flowsync.incident;
import com.flowsync.pipeline.Pipeline.Environment;
import java.time.Instant;
import java.util.List;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
public final class IncidentDtos{
 private IncidentDtos(){}
 @Schema(description="Incident note; author and timestamp are derived server-side")
 public record AddNote(@NotBlank @Size(max=2000)String body){}
 public record View(String id,String pipelineId,String projectId,Environment environment,Incident.State state,String title,
  int failureCount,String firstFailureRunId,Instant firstOccurredAt,String latestFailureRunId,Instant latestOccurredAt,
  String resolvedByRunId,String resolvedByUserId,Instant resolvedAt,boolean resolvedAutomatically,String acknowledgedBy,
  Instant acknowledgedAt,List<Incident.Note> notes,Instant createdAt,Instant updatedAt){
  public static View from(Incident i){return new View(i.getId(),i.getPipelineId(),i.getProjectId(),i.getEnvironment(),i.getState(),i.getTitle(),i.getFailureCount(),
   i.getFirstFailureRunId(),i.getFirstOccurredAt(),i.getLatestFailureRunId(),i.getLatestOccurredAt(),i.getResolvedByRunId(),i.getResolvedByUserId(),i.getResolvedAt(),
   i.isResolvedAutomatically(),i.getAcknowledgedBy(),i.getAcknowledgedAt(),List.copyOf(i.getNotes()),i.getCreatedAt(),i.getUpdatedAt());}
 }
 public record Evaluation(String incidentId,String eventType){}
}
