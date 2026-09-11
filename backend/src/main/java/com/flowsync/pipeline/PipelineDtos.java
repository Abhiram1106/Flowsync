package com.flowsync.pipeline;
import com.flowsync.pipeline.Pipeline.Environment;
import com.flowsync.pipeline.Pipeline.Provider;
import com.flowsync.run.RunDtos;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;
public final class PipelineDtos {
    private PipelineDtos() { }
    @Schema(description="Pipeline registration/update; credentials are always generated server-side")
    public record Write(@NotBlank @Size(max=100) String name, @NotNull Provider provider,
            @NotBlank @Size(max=100) @Pattern(regexp="[A-Za-z0-9_.-]+") String repositoryOwner,
            @NotBlank @Size(max=100) @Pattern(regexp="[A-Za-z0-9_.-]+") String repositoryName,
            @NotBlank @Size(max=200) @Pattern(regexp="[^\\p{Cntrl}]+") String workflowName,
            @NotNull Environment environment, Boolean isActive) { }
    @Schema(description="Pipeline metadata with no credential material")
    public record View(String id,String projectId,String name,Provider provider,String repositoryOwner,
            String repositoryName,String workflowName,Environment environment,boolean isActive,
            String webhookUrl,String webhookSecretLast4,Instant createdAt,Instant updatedAt,
            RunDtos.LatestStatus latestStatus,long runCount) { }
    @Schema(description="One-time credentials. Do not log or cache this response.")
    public record Created(String id,String name,String webhookUrl,String webhookSecret,String ingestToken,View pipeline) {
        @Override public String toString(){return "Created[redacted]";}
    }
    @Schema(description="One-time replacement credentials; both previous credentials are invalidated")
    public record Rotated(String pipelineId,String webhookSecret,String ingestToken,String webhookSecretLast4) {
        @Override public String toString(){return "Rotated[redacted]";}
    }
}
