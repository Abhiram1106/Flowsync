package com.flowsync.pipeline;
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

@Tag(name="Pipelines")
public class PipelineController{
 private final PipelineService service;private final Clock clock;
 public PipelineController(PipelineService service,Clock clock){this.service=service;this.clock=clock;}
 @PostMapping("/api/projects/{projectId}/pipelines")
 @Operation(summary="Register pipeline",description="Create pipeline credentials and return their plaintext exactly once. Store them securely before closing the response.")
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Pipeline created with one-time credentials")
 public ResponseEntity<ApiResponse<PipelineDtos.Created>> create(@PathVariable String projectId,@Valid @RequestBody PipelineDtos.Write input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(ApiResponse.success("Pipeline created successfully",service.create(projectId,input,user,request),clock));
 }
 @GetMapping({"/api/pipelines","/api/projects/{projectId}/pipelines"})
 @Operation(summary="List pipelines",description="Filter accessible pipelines by project, name, environment and latest persisted status.")
 public ApiResponse<PagedResponse<PipelineDtos.View>> list(@PathVariable(required=false)String projectId,@CurrentUser UserPrincipal user,
  @RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(required=false)String search,
  @RequestParam(required=false)Pipeline.Environment environment,@RequestParam(required=false)com.flowsync.run.PipelineStatus status){
  return ApiResponse.success("Pipelines loaded",service.list(user,projectId,page,size,search,environment,status),clock);
 }
 @GetMapping("/api/pipelines/{pipelineId}") @Operation(summary="Read pipeline",description="Return metadata, latest status and run count without secret material.")
 public ApiResponse<PipelineDtos.View> get(@PathVariable String pipelineId,@CurrentUser UserPrincipal user){return ApiResponse.success("Pipeline loaded",service.get(pipelineId,user),clock);}
 @PutMapping("/api/pipelines/{pipelineId}") @Operation(summary="Update pipeline",description="Update registration metadata or disable ingestion while retaining history.")
 public ApiResponse<PipelineDtos.View> update(@PathVariable String pipelineId,@Valid @RequestBody PipelineDtos.Write input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ApiResponse.success("Pipeline updated",service.update(pipelineId,input,user,request),clock);
 }
 @DeleteMapping("/api/pipelines/{pipelineId}") @Operation(summary="Delete pipeline",description="Transactionally delete the pipeline, runs, logs, incidents and related notifications.")
 public ApiResponse<Void> delete(@PathVariable String pipelineId,@CurrentUser UserPrincipal user,HttpServletRequest request){service.delete(pipelineId,user,request);return ApiResponse.success("Pipeline deleted",null,clock);}
 @PostMapping("/api/pipelines/{pipelineId}/rotate-secret") @Operation(summary="Rotate pipeline credentials",description="Invalidate both prior webhook secret and ingest token, returning replacements exactly once.")
 public ResponseEntity<ApiResponse<PipelineDtos.Rotated>> rotate(@PathVariable String pipelineId,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success("Credentials rotated",service.rotate(pipelineId,user,request),clock));
 }
}
