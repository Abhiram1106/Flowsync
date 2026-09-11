package com.flowsync.websocket;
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

@Tag(name="WebSocket")
public class TicketController{
 private final TicketService tickets;private final Clock clock;
 public TicketController(TicketService tickets,Clock clock){this.tickets=tickets;this.clock=clock;}
 @PostMapping("/api/ws/ticket") @Operation(summary="Issue WebSocket ticket",description="Single-use 32-byte ticket, valid for 60 seconds, bound to this authenticated session. Never put an access JWT in a URL.")
 public ResponseEntity<ApiResponse<TicketService.Issued>> issue(@CurrentUser UserPrincipal user){
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success("WebSocket ticket issued",tickets.issue(user),clock));
 }
}
