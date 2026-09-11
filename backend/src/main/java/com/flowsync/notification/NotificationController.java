package com.flowsync.notification;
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

@RequestMapping("/api/notifications") @Tag(name="Notifications")
public class NotificationController{
 private final NotificationService service;private final Clock clock;
 public NotificationController(NotificationService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping @Operation(summary="Notification centre",description="Page the current user's notifications with read/type/severity filters. ADMIN does not bypass personal notification ownership.")
 public ApiResponse<PagedResponse<NotificationDtos.View>> list(@CurrentUser UserPrincipal user,@RequestParam(defaultValue="0")int page,
 @RequestParam(defaultValue="20")int size,@RequestParam(required=false)Boolean read,@RequestParam(required=false)String type,
 @RequestParam(required=false)Notification.Severity severity){return ApiResponse.success("Notifications loaded",service.list(user,page,size,read,type,severity),clock);}
 @GetMapping("/unread-count") @Operation(summary="Unread count",description="Count unread notifications owned by this account.")
 public ApiResponse<NotificationDtos.Count> count(@CurrentUser UserPrincipal user){return ApiResponse.success("Unread count loaded",new NotificationDtos.Count(service.unread(user)),clock);}
 @PatchMapping("/{id}/read") @Operation(summary="Mark notification read",description="Update only a notification owned by this user.")
 public ApiResponse<NotificationDtos.View> read(@PathVariable String id,@CurrentUser UserPrincipal user){return ApiResponse.success("Notification marked read",service.read(id,user),clock);}
 @PostMapping("/read-all") @Operation(summary="Mark all read",description="Mark all unread notifications belonging to the authenticated account.")
 public ApiResponse<Void> all(@CurrentUser UserPrincipal user){service.readAll(user);return ApiResponse.success("Notifications marked read",null,clock);}
}
