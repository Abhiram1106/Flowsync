package com.flowsync.auth;

import com.flowsync.audit.AuditLog;
import com.flowsync.audit.AuditService;
import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.CryptoService;
import com.flowsync.security.JwtService;
import com.flowsync.security.Role;
import com.flowsync.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final RefreshSessionService sessions;
    private final JwtService jwt;
    private final AuditService audit;
    private final FlowSyncProperties properties;
    private final String dummyPasswordHash;

    public AuthService(UserRepository users, PasswordEncoder passwords, RefreshSessionService sessions,
                       JwtService jwt, AuditService audit, FlowSyncProperties properties, CryptoService crypto) {
        this.users = users;
        this.passwords = passwords;
        this.sessions = sessions;
        this.jwt = jwt;
        this.audit = audit;
        this.properties = properties;
        this.dummyPasswordHash = passwords.encode(crypto.randomToken());
    }

    public SessionResult register(AuthDtos.RegisterRequest input, HttpServletRequest request) {
        if (input.password().length() < properties.getAuth().getMinimumPasswordLength()
                || input.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new FlowSyncException(ErrorCode.VALIDATION_FAILED);
        }
        // Spend the same password hashing work before resolving duplicate emails or bootstrap ownership.
        String hash = passwords.encode(input.password());
        String email = normalizeEmail(input.email());
        boolean bootstrap = !users.existsByBootstrapAdminTrue();
        User user = newUser(input.name().strip(), email, hash, bootstrap);
        try {
            user = users.insert(user);
        } catch (DuplicateKeyException exception) {
            if (users.existsByEmail(email) || !bootstrap) { throw registrationRejected(request); }
            // A concurrent registration claimed the unique bootstrap-admin index. Retry as a USER.
            try { user = users.insert(newUser(input.name().strip(), email, hash, false)); }
            catch (DuplicateKeyException duplicate) { throw registrationRejected(request); }
        }
        RefreshSessionService.Grant grant = sessions.open(user.getId());
        audit.record(RefreshSessionService.principal(grant.user(), grant.familyId()), AuditLog.Action.REGISTER,
                "USER", user.getId(), Map.of(), AuditLog.Outcome.SUCCESS, request);
        return response(grant);
    }

    public SessionResult login(AuthDtos.LoginRequest input, HttpServletRequest request) {
        User user = users.findByEmail(normalizeEmail(input.email())).orElse(null);
        boolean byteLimit = input.password().getBytes(StandardCharsets.UTF_8).length <= 72;
        String candidate = byteLimit ? input.password() : dummyPasswordHash;
        boolean matches = passwords.matches(candidate, user == null || !byteLimit ? dummyPasswordHash : user.getPasswordHash());
        if (!matches || !byteLimit || user == null || !user.isEnabled()) {
            audit.record(null, AuditLog.Action.LOGIN, "USER", null,
                    Map.of("reason", "invalid_credentials"), AuditLog.Outcome.FAILURE, request);
            throw new FlowSyncException(ErrorCode.INVALID_CREDENTIALS);
        }
        RefreshSessionService.Grant grant = sessions.open(user.getId());
        audit.record(RefreshSessionService.principal(grant.user(), grant.familyId()), AuditLog.Action.LOGIN,
                "USER", user.getId(), Map.of(), AuditLog.Outcome.SUCCESS, request);
        return response(grant);
    }

    public SessionResult refresh(String cookie, HttpServletRequest request) {
        RefreshSessionService.Grant grant = sessions.rotate(cookie, request);
        audit.record(RefreshSessionService.principal(grant.user(), grant.familyId()), AuditLog.Action.REFRESH,
                "USER", grant.user().getId(), Map.of(), AuditLog.Outcome.SUCCESS, request);
        return response(grant);
    }

    public AuthDtos.UserProfile me(UserPrincipal principal) {
        User user = users.findById(principal.getId())
                .orElseThrow(() -> new FlowSyncException(ErrorCode.TOKEN_INVALID));
        if (!sessions.isActive(user, principal.getSessionId())) { throw new FlowSyncException(ErrorCode.TOKEN_INVALID); }
        return AuthDtos.UserProfile.from(user);
    }

    public void logout(UserPrincipal principal, HttpServletRequest request) {
        sessions.revoke(principal.getId(), principal.getSessionId());
        audit.record(principal, AuditLog.Action.LOGOUT, "USER", principal.getId(), Map.of(), AuditLog.Outcome.SUCCESS, request);
    }

    private SessionResult response(RefreshSessionService.Grant grant) {
        JwtService.IssuedToken token = jwt.issue(RefreshSessionService.principal(grant.user(), grant.familyId()), grant.expiresAt());
        return new SessionResult(new AuthDtos.AuthResponse(token.value(), "Bearer", token.expiresInSeconds(),
                AuthDtos.UserProfile.from(grant.user())), grant.refreshToken(), grant.expiresAt());
    }

    private User newUser(String name, String email, String hash, boolean bootstrap) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(hash);
        user.setRole(bootstrap ? Role.ADMIN : Role.USER);
        user.setBootstrapAdmin(bootstrap);
        return user;
    }

    private FlowSyncException registrationRejected(HttpServletRequest request) {
        audit.record(null, AuditLog.Action.REGISTER, "USER", null,
                Map.of("reason", "registration_rejected"), AuditLog.Outcome.FAILURE, request);
        return new FlowSyncException(ErrorCode.REGISTRATION_REJECTED);
    }

    private String normalizeEmail(String email) { return email.strip().toLowerCase(Locale.ROOT); }
    public record SessionResult(AuthDtos.AuthResponse response, String refreshToken, Instant refreshExpiresAt) {
        @Override public String toString() { return "SessionResult[redacted]"; }
    }
}
