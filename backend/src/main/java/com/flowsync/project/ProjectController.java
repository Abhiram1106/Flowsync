package com.flowsync.project;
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

@RequestMapping("/api/projects") @Tag(name="Projects")
public class ProjectController{
 private final ProjectService service;private final Clock clock;private final com.flowsync.dashboard.DashboardService dashboard;
 public ProjectController(ProjectService service,Clock clock,com.flowsync.dashboard.DashboardService dashboard){this.service=service;this.clock=clock;this.dashboard=dashboard;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 @Operation(summary="Create project",description="Assign ownership from the authenticated user and allocate an owner-scoped slug.")
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Project created")
 public ApiResponse<ProjectDtos.View> create(@Valid @RequestBody ProjectDtos.Write input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ApiResponse.success("Project created successfully",service.create(input,user,request),clock);
 }
 @GetMapping @Operation(summary="List projects",description="Paginated accessible projects with escaped literal name search.")
 public ApiResponse<PagedResponse<ProjectDtos.View>> list(@CurrentUser UserPrincipal user,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(required=false)String search){
  return ApiResponse.success("Projects loaded",service.list(user,page,size,search),clock);
 }
 @GetMapping("/{projectId}") @Operation(summary="Read project",description="Return metadata and persisted counts after ownership validation.")
 public ApiResponse<ProjectDtos.View> get(@PathVariable String projectId,@CurrentUser UserPrincipal user){return ApiResponse.success("Project loaded",service.get(projectId,user),clock);}
 @GetMapping("/{projectId}/summary") @Operation(summary="Project summary",description="Return persisted counts, health and recent activity for an accessible project.")
 public ApiResponse<com.flowsync.dashboard.DashboardDtos.ProjectSummary> summary(@PathVariable String projectId,@CurrentUser UserPrincipal user){
  return ApiResponse.success("Project summary loaded",dashboard.projectSummary(projectId,user),clock);
 }
 @PutMapping("/{projectId}") @Operation(summary="Update project",description="Update metadata or disable the project while retaining its history.")
 public ApiResponse<ProjectDtos.View> update(@PathVariable String projectId,@Valid @RequestBody ProjectDtos.Write input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ApiResponse.success("Project updated",service.update(projectId,input,user,request),clock);
 }
 @DeleteMapping("/{projectId}") @Operation(summary="Delete project",description="Transactionally delete the project, pipelines, runs, run logs, incidents and associated notifications; retain audit metadata.")
 public ApiResponse<Void> delete(@PathVariable String projectId,@CurrentUser UserPrincipal user,HttpServletRequest request){service.delete(projectId,user,request);return ApiResponse.success("Project deleted",null,clock);}
}
