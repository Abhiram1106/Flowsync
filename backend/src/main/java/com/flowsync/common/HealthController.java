package com.flowsync.common;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Public health")
public class HealthController {
    private final Clock clock;
    private final String version;

    public HealthController(Clock clock, @Value("${info.app.version}") String version) {
        this.clock = clock;
        this.version = version;
    }

    @GetMapping("/api/health")
    @Operation(summary = "Check liveness", description = "Liveness only; exposes no dependency or account details.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Application is alive",
            content = @Content(schema = @Schema(implementation = HealthResponse.class))))
    public HealthResponse health() {
        return new HealthResponse("UP", version, clock.instant());
    }

    @Schema(description = "Minimal public liveness response; deliberately not an API data envelope")
    public record HealthResponse(String status, String version, Instant timestamp) { }
}
