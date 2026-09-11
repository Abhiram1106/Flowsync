package com.flowsync.dashboard;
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

@Tag(name="Dashboard")
public class DashboardController{
 private final DashboardService service;private final Clock clock;
 public DashboardController(DashboardService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping("/api/dashboard/summary") @Operation(summary="Dashboard summary",description="Return accessible resource counts, latest execution activity, incidents and average available pipeline health.")
 public ApiResponse<DashboardDtos.Summary> summary(@CurrentUser UserPrincipal user){return ApiResponse.success("Dashboard loaded",service.summary(user),clock);}
 @GetMapping("/api/dashboard/failure-trend") @Operation(summary="Failure trend",description="UTC daily success/failure counts from persisted runs; days is bounded to 1–90.")
 public ApiResponse<java.util.List<DashboardDtos.FailureBucket>> trend(@CurrentUser UserPrincipal user,@RequestParam(defaultValue="14")int days){return ApiResponse.success("Trend loaded",service.trend(user,days),clock);}
 @GetMapping("/api/dashboard/activity") @Operation(summary="Activity timeline",description="Merge persisted run logs, incident transitions, recovery notifications and rejected webhook deliveries.")
 public ApiResponse<java.util.List<DashboardDtos.Activity>> activity(@CurrentUser UserPrincipal user,@RequestParam(defaultValue="20")int limit){return ApiResponse.success("Activity loaded",service.activity(user,limit),clock);}
 @GetMapping("/api/environments") @Operation(summary="Environment rollups",description="Compute development, staging and production counters from accessible pipelines and historical run environments.")
 public ApiResponse<java.util.List<DashboardDtos.EnvironmentSummary>> environments(@CurrentUser UserPrincipal user){return ApiResponse.success("Environments loaded",service.environments(user),clock);}
}
