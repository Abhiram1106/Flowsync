package com.flowsync.incident;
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

@RequestMapping("/api/incidents") @Tag(name="Incidents")
public class IncidentController{
 private final IncidentService service;private final Clock clock;
 public IncidentController(IncidentService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping @Operation(summary="List incidents",description="Page incidents scoped to accessible projects and optional state, pipeline and environment filters.")
 public ApiResponse<PagedResponse<IncidentDtos.View>> list(@CurrentUser UserPrincipal user,@RequestParam(required=false)Incident.State state,
 @RequestParam(required=false)String pipelineId,@RequestParam(required=false)com.flowsync.pipeline.Pipeline.Environment environment,
 @RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return ApiResponse.success("Incidents loaded",service.list(user,state,pipelineId,environment,page,size),clock);}
 @GetMapping("/{id}") @Operation(summary="Read incident",description="Include transition timestamps and author-attributed notes after ownership validation.")
 public ApiResponse<IncidentDtos.View> get(@PathVariable String id,@CurrentUser UserPrincipal user){return ApiResponse.success("Incident loaded",service.get(id,user),clock);}
 @PostMapping("/{id}/acknowledge") @Operation(summary="Acknowledge incident",description="Transition OPEN to ACKNOWLEDGED, recording actor and time.")
 public ApiResponse<IncidentDtos.View> acknowledge(@PathVariable String id,@CurrentUser UserPrincipal user,HttpServletRequest request){return ApiResponse.success("Incident acknowledged",service.acknowledge(id,user,request),clock);}
 @PostMapping("/{id}/resolve") @Operation(summary="Resolve incident",description="Manually resolve an active incident and write an audit entry.")
 public ApiResponse<IncidentDtos.View> resolve(@PathVariable String id,@CurrentUser UserPrincipal user,HttpServletRequest request){return ApiResponse.success("Incident resolved",service.resolve(id,user,request),clock);}
 @PostMapping("/{id}/notes") @Operation(summary="Add incident note",description="Append a bounded note with authenticated author and server timestamp.")
 public ApiResponse<IncidentDtos.View> note(@PathVariable String id,@Valid @RequestBody IncidentDtos.AddNote input,@CurrentUser UserPrincipal user,HttpServletRequest request){return ApiResponse.success("Note added",service.note(id,input,user,request),clock);}
}
