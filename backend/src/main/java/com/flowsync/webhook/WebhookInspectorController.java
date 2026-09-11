package com.flowsync.webhook;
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

@RequestMapping("/api/webhooks/deliveries") @Tag(name="Webhook inspector")
public class WebhookInspectorController{
 private final org.springframework.data.mongodb.core.MongoTemplate mongo;private final ResourceAccessGuard guard;private final Clock clock;
 public WebhookInspectorController(org.springframework.data.mongodb.core.MongoTemplate mongo,ResourceAccessGuard guard,Clock clock){this.mongo=mongo;this.guard=guard;this.clock=clock;}
 @GetMapping @Operation(summary="Inspect webhook deliveries",description="Show redacted metadata for owned pipelines; ADMIN also sees unmatched and malformed attempts.")
 public ApiResponse<PagedResponse<WebhookDtos.Delivery>> list(@CurrentUser UserPrincipal user,@RequestParam(defaultValue="0")int page,
  @RequestParam(defaultValue="20")int size,@RequestParam(required=false)String pipelineId){
  org.springframework.data.mongodb.core.query.Query q=new org.springframework.data.mongodb.core.query.Query();
  if(pipelineId!=null){guard.requirePipelineAccess(pipelineId,user);q.addCriteria(org.springframework.data.mongodb.core.query.Criteria.where("pipelineId").is(pipelineId));}
  else q.addCriteria(guard.deliveryScope(user));
  return ApiResponse.success("Deliveries loaded",PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,java.util.Set.of("receivedAt"),"receivedAt"),WebhookEvent.class,WebhookDtos.Delivery::from),clock);
 }
 @GetMapping("/{id}") @Operation(summary="Read delivery metadata",description="Apply pipeline ownership and omit raw bodies, credentials and signature headers.")
 public ApiResponse<WebhookDtos.Delivery> get(@PathVariable String id,@CurrentUser UserPrincipal user){
  WebhookEvent event=guard.requireDeliveryAccess(id,user);
  return ApiResponse.success("Delivery loaded",WebhookDtos.Delivery.from(event),clock);
 }
}
