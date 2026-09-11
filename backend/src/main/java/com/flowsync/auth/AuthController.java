package com.flowsync.auth;

import com.flowsync.common.ApiResponse;
import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.security.CurrentUser;
import com.flowsync.security.RefreshCookieService;
import com.flowsync.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Clock;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Account registration, bearer access and rotating refresh sessions")
@ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Origin or access rejected"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal error; correlation ID supplied"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "Storage unavailable")
})
public class AuthController {
    private final AuthService auth;
    private final RefreshCookieService cookies;
    private final Clock clock;
    public AuthController(AuthService auth, RefreshCookieService cookies, Clock clock) {
        this.auth = auth;
        this.cookies = cookies;
        this.clock = clock;
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Register an account", description = "First successful bootstrap registration becomes ADMIN; later accounts are USER. Sets a Secure refresh cookie.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account and session created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Registration rejected or concurrent session conflict"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "415", description = "JSON request required")
    })
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> register(@Valid @RequestBody AuthDtos.RegisterRequest input,
            HttpServletRequest request, HttpServletResponse response) {
        return session(auth.register(input, request), response, HttpStatus.CREATED, "Account registered successfully");
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Sign in", description = "Generic credential rejection for unknown emails, wrong passwords and disabled accounts. Access tokens expire within 15 minutes.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Signed in; access token and profile returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Concurrent session update conflict"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "415", description = "JSON request required")
    })
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> login(@Valid @RequestBody AuthDtos.LoginRequest input,
            HttpServletRequest request, HttpServletResponse response) {
        return session(auth.login(input, request), response, HttpStatus.OK, "Signed in successfully");
    }

    @PostMapping("/refresh")
    @SecurityRequirement(name = "refreshCookie")
    @Operation(summary = "Rotate a refresh session", description = "Requires the HttpOnly refresh cookie and an explicitly allowed Origin. Reusing a consumed token revokes its session family.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Fresh access token and rotated cookie"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, expired or reused refresh token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Concurrent session update conflict")
    })
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> refresh(HttpServletRequest request, HttpServletResponse response) {
        cookies.requireTrustedRefreshOrigin(request);
        try {
            return session(auth.refresh(cookies.read(request), request), response, HttpStatus.OK, "Session refreshed successfully");
        } catch (FlowSyncException exception) {
            if (exception.errorCode() == ErrorCode.REFRESH_TOKEN_INVALID) { cookies.clear(response); }
            throw exception;
        }
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Read current profile", description = "Returns the current enabled database account, never password or session hashes.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Current user profile"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, expired or revoked session")
    })
    public ResponseEntity<ApiResponse<AuthDtos.UserProfile>> me(@CurrentUser UserPrincipal user) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Profile loaded successfully", auth.me(user), clock));
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Sign out this session", description = "Revokes the JWT-bound refresh family and clears its cookie. Subsequent access with that family is rejected.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Session revoked"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, expired or revoked session")
    })
    public ResponseEntity<ApiResponse<Void>> logout(@CurrentUser UserPrincipal user,
            HttpServletRequest request, HttpServletResponse response) {
        auth.logout(user, request);
        cookies.clear(response);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Signed out successfully", null, clock));
    }

    private ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> session(AuthService.SessionResult result,
            HttpServletResponse response, HttpStatus status, String message) {
        cookies.set(response, result.refreshToken(), result.refreshExpiresAt());
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(message, result.response(), clock));
    }
}
