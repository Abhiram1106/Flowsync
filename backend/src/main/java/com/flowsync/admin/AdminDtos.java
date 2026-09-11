package com.flowsync.admin;
import com.flowsync.security.Role;
import com.flowsync.config.IngestionMetrics;
import jakarta.validation.constraints.NotNull;
public final class AdminDtos{
 private AdminDtos(){}
 public record ChangeRole(@NotNull Role role){}
 public record ChangeStatus(@NotNull Boolean enabled){}
 public record SystemHealth(String status,String mongoStatus,double mongoLatencyMs,int activeSessions,long totalSubscriptions,
  IngestionMetrics.Snapshot ingestion,long uptimeSeconds,String version){}
}
