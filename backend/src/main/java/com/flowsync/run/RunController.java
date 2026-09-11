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
import java.time.Instant;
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

@Tag(name="Runs")
public class RunController{
 private final RunQueryService service;private final Clock clock;
 public RunController(RunQueryService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping({"/api/runs","/api/projects/{pathProjectId}/runs","/api/pipelines/{pathPipelineId}/runs"})
 @Operation(summary="Search run history",description="Page persisted runs using project/pipeline/status/environment/branch/time filters. from is inclusive and to is exclusive; sort is field,asc or field,desc.")
 public ApiResponse<PagedResponse<RunDtos.View>> list(@CurrentUser UserPrincipal user,
  @PathVariable(required=false)String pathProjectId,@PathVariable(required=false)String pathPipelineId,
  @RequestParam(required=false)String projectId,@RequestParam(required=false)String pipelineId,
  @RequestParam(required=false)PipelineStatus status,@RequestParam(required=false)com.flowsync.pipeline.Pipeline.Environment environment,
  @RequestParam(required=false)String branch,@RequestParam(required=false)Instant from,@RequestParam(required=false)Instant to,
  @RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(required=false)String sort){
  if(pathProjectId!=null&&projectId!=null&&!pathProjectId.equals(projectId)||pathPipelineId!=null&&pipelineId!=null&&!pathPipelineId.equals(pipelineId))throw new FlowSyncException(ErrorCode.INVALID_FILTER);
  var filter=new RunDtos.Filter(status,environment,pathProjectId==null?projectId:pathProjectId,pathPipelineId==null?pipelineId:pathPipelineId,branch,from,to,page,size,sort);
  return ApiResponse.success("Runs loaded",service.list(user,filter),clock);
 }
 @GetMapping("/api/pipelines/{pipelineId}/runs/{runId}") @Operation(summary="Read run",description="Validate both pipeline and run ownership, including their relationship.")
 public ApiResponse<RunDtos.View> detail(@PathVariable String pipelineId,@PathVariable String runId,@CurrentUser UserPrincipal user){return ApiResponse.success("Run loaded",service.detail(pipelineId,runId,user),clock);}
 @GetMapping("/api/pipelines/{pipelineId}/latest-status") @Operation(summary="Latest pipeline status",description="Use the Doc's latest-status fields; null measurements and hasRun=false indicate no execution yet.")
 public ApiResponse<RunDtos.LatestStatus> latest(@PathVariable String pipelineId,@CurrentUser UserPrincipal user){return ApiResponse.success("Latest status loaded",service.latest(pipelineId,user),clock);}
 @GetMapping("/api/runs/{runId}/logs") @Operation(summary="Read run metadata logs",description="Paginated redacted webhook metadata, not GitHub console log streaming.")
 public ApiResponse<PagedResponse<RunDtos.Log>> logs(@PathVariable String runId,@CurrentUser UserPrincipal user,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){
  return ApiResponse.success("Logs loaded",service.logs(runId,user,page,size),clock);
 }
}
