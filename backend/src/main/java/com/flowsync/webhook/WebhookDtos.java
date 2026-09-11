package com.flowsync.webhook;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.flowsync.common.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;
public final class WebhookDtos{
 private WebhookDtos(){}
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record GitHubPayload(Repository repository,@JsonProperty("workflow_run")WorkflowRun workflowRun){}
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record Repository(Actor owner,String name){}
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record Actor(String login){}
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record Commit(String message){}
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record WorkflowRun(Long id,String name,String path,String status,String conclusion,
  @JsonProperty("head_branch")String branch,@JsonProperty("head_sha")String commitSha,
  @JsonProperty("head_commit")Commit commit,Actor actor,@JsonProperty("html_url")String url,
  @JsonProperty("run_started_at")Instant startedAt,@JsonProperty("updated_at")Instant updatedAt,
  @JsonProperty("run_attempt")Integer attempt){}
 @Schema(description="Fallback workflow event; deliveryId is required for replay protection. status accepts internal names or the Doc's job.status aliases.")
 public record Ingest(
  @NotBlank @Size(max=128) @Pattern(regexp="[A-Za-z0-9_.:-]+")String deliveryId,
  @NotBlank @Size(max=100)String repositoryOwner,@NotBlank @Size(max=100)String repositoryName,
  @NotBlank @Size(max=200)String workflowName,@NotBlank @Size(max=100)String externalRunId,
  @NotBlank @Size(max=40)String status,@Size(max=200)String branch,@Size(max=64)String commitSha,
  @Size(max=2000)String commitMessage,@Size(max=100)String triggeredBy,
  @Size(max=1000) @Pattern(regexp="^$|https://[^\\s]+")String runUrl,Instant startedAt,Instant completedAt,Instant updatedAt,
  @Min(1) @Max(100000)Integer attempt,@Size(max=2000)String failureReason){
   @Override public String toString(){return "Ingest[metadata suppressed]";}
 }
 @Schema(description="Ingestion result; duplicate deliveries and stale transitions never create another run")
 public record Result(boolean processed,boolean duplicate,boolean stateChanged,String runId){}
 @Schema(description="Redacted webhook delivery metadata")
 public record Delivery(String id,String provider,String eventType,String deliveryId,String repositoryFullName,
  String pipelineId,boolean signatureValid,boolean processed,boolean duplicate,String failureReason,ErrorCode errorCode,
  long processingDurationMs,int httpStatus,Instant receivedAt,Instant createdAt){
  public static Delivery from(WebhookEvent e){return new Delivery(e.getId(),e.getProvider(),e.getEventType(),
   e.getSuppliedDeliveryId(),e.getRepositoryFullName(),e.getPipelineId(),e.isSignatureValid(),e.isProcessed(),
   e.isDuplicate(),e.getFailureReason(),e.getErrorCode(),e.getProcessingDurationMs(),e.getHttpStatus(),e.getReceivedAt(),e.getCreatedAt());}
 }
}
