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
@Tag(name="Webhooks")
@ApiResponses({
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200",description="Processed or duplicate"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="202",description="Unsupported event audited"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Malformed webhook"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="401",description="Invalid signature or token"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="404",description="Unregistered pipeline"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="409",description="Inactive, ambiguous or concurrent pipeline state"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="413",description="Payload too large"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="429",description="Rate limit exceeded"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="500",description="Internal failure"),
 @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="503",description="Storage unavailable")
})

public class DirectIngestController{
 private final WebhookService service;private final Clock clock;
 public DirectIngestController(WebhookService service,Clock clock){this.service=service;this.clock=clock;}
 @PostMapping(value="/api/webhooks/ingest",consumes=MediaType.APPLICATION_JSON_VALUE)
 @SecurityRequirement(name="ingestToken")
 @io.swagger.v3.oas.annotations.parameters.RequestBody(required=true,content=@io.swagger.v3.oas.annotations.media.Content(schema=@io.swagger.v3.oas.annotations.media.Schema(implementation=WebhookDtos.Ingest.class)))
 @Operation(summary="Receive compact workflow event",description="Fallback ingress authenticated with a per-pipeline token hash. Body includes a unique deliveryId and repository/workflow identity.")
 public ApiResponse<WebhookDtos.Result> receive(@RequestBody byte[] raw,@RequestHeader(value="X-FlowSync-Token",required=false)String token){
  return ApiResponse.success("Webhook processed successfully",service.ingest(raw,token),clock);
 }
}
