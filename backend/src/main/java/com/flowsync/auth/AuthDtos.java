package com.flowsync.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flowsync.security.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public final class AuthDtos {
    private AuthDtos() { }

    @Schema(description = "Account registration; role and owner IDs are never accepted")
    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 10, max = 72, message = "Password must contain between 10 and 72 characters.")
            @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
        @AssertTrue(message = "Password must occupy at most 72 UTF-8 bytes.")
        @JsonIgnore
        public boolean isPasswordWithinByteLimit() {
            return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }
        @Override public String toString() { return "RegisterRequest[redacted]"; }
    }

    @Schema(description = "Sign-in credentials")
    public record LoginRequest(@NotBlank @Email @Size(max = 254) String email,
                               @NotBlank @Size(max = 72)
                               @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
        @Override public String toString() { return "LoginRequest[redacted]"; }
    }

    @Schema(description = "Safe current-user profile")
    public record UserProfile(String id, String name, String email, Role role, boolean enabled,
                              Instant lastLoginAt, Instant createdAt, Instant updatedAt) {
        public static UserProfile from(User user) {
            return new UserProfile(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                    user.isEnabled(), user.getLastLoginAt(), user.getCreatedAt(), user.getUpdatedAt());
        }
    }

    @Schema(description = "Access token and profile; refresh token is set only as an HttpOnly cookie")
    public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds, UserProfile user) {
        @Override public String toString() { return "AuthResponse[redacted]"; }
    }
}
