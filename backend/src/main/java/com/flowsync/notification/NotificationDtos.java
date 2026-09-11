package com.flowsync.notification;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;
@Schema(description="Notification centre DTOs")
public final class NotificationDtos{
 private NotificationDtos(){}
 public record View(String id,String type,Notification.Severity severity,String title,String message,String projectId,
  String pipelineId,String runId,String incidentId,boolean read,Instant readAt,Instant createdAt){
  public static View from(Notification n){return new View(n.getId(),n.getType(),n.getSeverity(),n.getTitle(),n.getMessage(),n.getProjectId(),n.getPipelineId(),n.getRunId(),n.getIncidentId(),n.isRead(),n.getReadAt(),n.getCreatedAt());}
 }
 public record Count(long count){}
}
