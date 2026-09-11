package com.flowsync.audit;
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

@Tag(name="Audit")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
public class AuditController{
 private final org.springframework.data.mongodb.core.MongoTemplate mongo;private final Clock clock;
 public AuditController(org.springframework.data.mongodb.core.MongoTemplate mongo,Clock clock){this.mongo=mongo;this.clock=clock;}
 @GetMapping("/api/audit-logs") @Operation(summary="Audit trail",description="ADMIN-only filtered audit metadata; credential fields are excluded before persistence.")
 public ApiResponse<PagedResponse<AuditDtos.View>> list(@RequestParam(required=false)String actorId,@RequestParam(required=false)AuditLog.Action action,
 @RequestParam(required=false)String resourceType,@RequestParam(required=false)java.time.Instant from,@RequestParam(required=false)java.time.Instant to,
 @RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){
  QueryOptions.dateRange(from,to);var q=new org.springframework.data.mongodb.core.query.Query();
  if(actorId!=null)q.addCriteria(org.springframework.data.mongodb.core.query.Criteria.where("actorId").is(QueryOptions.search(actorId)));
  if(action!=null)q.addCriteria(org.springframework.data.mongodb.core.query.Criteria.where("action").is(action));
  if(resourceType!=null)q.addCriteria(org.springframework.data.mongodb.core.query.Criteria.where("resourceType").is(QueryOptions.search(resourceType)));
  if(from!=null||to!=null){var c=org.springframework.data.mongodb.core.query.Criteria.where("createdAt");if(from!=null)c.gte(from);if(to!=null)c.lt(to);q.addCriteria(c);}
  return ApiResponse.success("Audit logs loaded",PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,java.util.Set.of("createdAt"),"createdAt"),AuditLog.class,AuditDtos.View::from),clock);
 }
}
