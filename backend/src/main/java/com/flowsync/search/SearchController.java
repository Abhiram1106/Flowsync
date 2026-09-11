package com.flowsync.search;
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

@Tag(name="Search")
public class SearchController{
 private final SearchService service;private final Clock clock;
 public SearchController(SearchService service,Clock clock){this.service=service;this.clock=clock;}
 @GetMapping("/api/search") @Operation(summary="Global search",description="Return up to eight matches in each authorized category. Search is an escaped literal, capped at 100 characters.")
 public ApiResponse<SearchDtos.Results> search(@RequestParam String q,@CurrentUser UserPrincipal user){return ApiResponse.success("Search completed",service.search(q,user),clock);}
}
