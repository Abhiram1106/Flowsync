package com.flowsync.project;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import com.flowsync.pipeline.Pipeline.Environment;
public final class ProjectDtos {
    private ProjectDtos() { }
    @Schema(description="Project metadata; ownership and slug are server-assigned")
    public record Write(@NotBlank @Size(max=100) String name, @Size(max=2000) String description,
            @Size(max=500) @Pattern(regexp="^$|https://[^\\s]+",message="Use an HTTPS repository URL.") String repositoryUrl,
            Boolean isActive) { }
    @Schema(description="Project with persisted counts and activity")
    public record View(String id, String ownerId, String name, String description, String slug,
            String repositoryUrl, boolean isActive, Instant createdAt, Instant updatedAt,
            long pipelineCount, long runCount, long successfulRuns, long failedRuns, long runningPipelines,
            List<Environment> environments, Instant lastActivityAt) { }
}
