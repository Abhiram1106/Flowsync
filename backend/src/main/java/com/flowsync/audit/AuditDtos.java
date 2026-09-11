package com.flowsync.audit;
import java.time.Instant;
import java.util.Map;
public final class AuditDtos{
 private AuditDtos(){}
 public record View(String id,String actorId,String actorEmail,AuditLog.Action action,String resourceType,String resourceId,
  String ipAddress,String userAgent,String correlationId,Map<String,Object> metadata,AuditLog.Outcome outcome,Instant createdAt){
  public static View from(AuditLog a){return new View(a.getId(),a.getActorId(),a.getActorEmail(),a.getAction(),a.getResourceType(),a.getResourceId(),a.getIpAddress(),a.getUserAgent(),a.getCorrelationId(),a.getMetadata(),a.getOutcome(),a.getCreatedAt());}
 }
}
