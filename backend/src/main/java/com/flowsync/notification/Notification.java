package com.flowsync.notification;
import com.flowsync.common.BaseDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flowsync.alert.AlertPayload;
import java.time.Instant;
import lombok.Getter;import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
@Getter @Setter @Document("notifications")
public class Notification extends BaseDocument{
 private String userId;private String type;private Severity severity;private String title;private String message;
 private String projectId;private String pipelineId;private String runId;private String incidentId;
 private boolean read;private Instant readAt;
 @JsonIgnore private String effectKey;
 private AlertPayload alert;
 public enum Severity{INFO,WARNING,CRITICAL}
}
