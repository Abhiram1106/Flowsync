package com.flowsync.admin;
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

@RequestMapping("/api/admin") @Tag(name="Administration")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
public class AdminController{
 private final AdminService service;private final Clock clock;
 public AdminController(AdminService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping("/users") @Operation(summary="List users",description="ADMIN-only paginated safe profiles.")
 public ApiResponse<PagedResponse<com.flowsync.auth.AuthDtos.UserProfile>> users(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return ApiResponse.success("Users loaded",service.users(page,size),clock);}
 @PatchMapping("/users/{id}/role") @Operation(summary="Change role",description="Reject self-demotion and changes that remove the last enabled ADMIN; invalidate changed sessions.")
 public ApiResponse<com.flowsync.auth.AuthDtos.UserProfile> role(@PathVariable String id,@Valid @RequestBody AdminDtos.ChangeRole input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ApiResponse.success("Role updated",service.role(id,input.role(),user,request),clock);
 }
 @PatchMapping("/users/{id}/status") @Operation(summary="Enable or disable account",description="Reject self-disable and disabling the last ADMIN. Disabled sessions are revoked.")
 public ApiResponse<com.flowsync.auth.AuthDtos.UserProfile> status(@PathVariable String id,@Valid @RequestBody AdminDtos.ChangeStatus input,@CurrentUser UserPrincipal user,HttpServletRequest request){
  return ApiResponse.success("Account status updated",service.status(id,input.enabled(),user,request),clock);
 }
 @GetMapping("/system-health") @Operation(summary="System health",description="ADMIN-only Mongo ping latency, process uptime, WebSocket counts and process-local ingestion counters.")
 public ApiResponse<AdminDtos.SystemHealth> health(){return ApiResponse.success("System health loaded",service.health(),clock);}
}
