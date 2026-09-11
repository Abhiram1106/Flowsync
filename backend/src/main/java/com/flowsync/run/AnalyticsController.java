package com.flowsync.run;
import com.flowsync.common.*;
import com.flowsync.security.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Clock;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@SecurityRequirement(name="bearerAuth")
@ApiResponses({
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200",description="Successful operation"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request or filters"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="401",description="Authentication required"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="403",description="Permission denied"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="404",description="Resource not found"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="409",description="State or concurrent update conflict"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="429",description="Rate limit exceeded"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="500",description="Internal error; correlation ID supplied"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="503",description="Storage unavailable")
})

@Tag(name="Analytics")
public class AnalyticsController{
 private final AnalyticsService service;private final Clock clock;
 public AnalyticsController(AnalyticsService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping("/api/pipelines/{pipelineId}/analytics") @Operation(summary="Pipeline analytics",description="Deterministic health factors, failure streak and median duration regression. Insufficient samples return unavailable values.")
 public ApiResponse<AnalyticsDtos.Analytics> get(@PathVariable String pipelineId,@CurrentUser UserPrincipal user){return ApiResponse.success("Analytics loaded",service.get(pipelineId,user),clock);}
 @GetMapping("/api/pipelines/compare") @Operation(summary="Compare pipelines",description="Compute the same metrics for up to four owned or ADMIN-accessible pipeline IDs.")
 public ApiResponse<java.util.List<AnalyticsDtos.Comparison>> compare(@RequestParam String ids,@CurrentUser UserPrincipal user){return ApiResponse.success("Comparison loaded",service.compare(ids,user),clock);}
}
