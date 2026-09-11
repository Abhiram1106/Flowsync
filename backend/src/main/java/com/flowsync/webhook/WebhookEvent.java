package com.flowsync.webhook;
import com.flowsync.common.BaseDocument;
import com.flowsync.common.ErrorCode;
import java.time.Instant;
import lombok.Getter;import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
@Getter @Setter @Document("webhook_events")
public class WebhookEvent extends BaseDocument{
 private String provider="GITHUB_ACTIONS";private String eventType;private String deliveryId;
 private String suppliedDeliveryId;private String repositoryFullName;private String pipelineId;
 private boolean signatureValid;private boolean processed;private boolean duplicate;private String failureReason;
 private ErrorCode errorCode;private long processingDurationMs;private int httpStatus;private Instant receivedAt;
}
