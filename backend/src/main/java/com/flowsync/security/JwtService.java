package com.flowsync.security;

import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.config.FlowSyncProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private static final String ISSUER = "flowsync";
    private final SecretKey key;
    private final Clock clock;
    private final long ttlMillis;

    public JwtService(FlowSyncProperties properties, Clock clock) {
        byte[] bytes = Base64.getDecoder().decode(properties.getAuth().getJwtSecret());
        try { this.key = new SecretKeySpec(bytes, "HmacSHA256"); }
        finally { Arrays.fill(bytes, (byte) 0); }
        this.clock = clock;
        this.ttlMillis = properties.getAuth().getAccessTokenTtlMs();
    }

    public IssuedToken issue(UserPrincipal user, Instant sessionExpiry) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusMillis(ttlMillis);
        if (sessionExpiry.isBefore(expiresAt)) { expiresAt = sessionExpiry; }
        if (!expiresAt.isAfter(now.plusSeconds(1))) { throw new FlowSyncException(ErrorCode.REFRESH_TOKEN_INVALID); }
        String value = Jwts.builder().issuer(ISSUER).subject(user.getId())
                .claim("email", user.getEmail()).claim("role", user.getRole().name())
                .claim("sid", user.getSessionId()).id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now)).expiration(Date.from(expiresAt))
                .signWith(key, Jwts.SIG.HS256).compact();
        return new IssuedToken(value, Math.max(0, expiresAt.getEpochSecond() - now.getEpochSecond()));
    }

    public VerifiedToken verify(String value) {
        if (value == null || value.length() > 4096) { throw invalid(); }
        try {
            var signed = Jwts.parser().verifyWith(key).requireIssuer(ISSUER)
                    .clock(() -> Date.from(clock.instant())).build().parseSignedClaims(value);
            Claims claims = signed.getPayload();
            String subject = claims.getSubject();
            String email = claims.get("email", String.class);
            String sessionId = claims.get("sid", String.class);
            String role = claims.get("role", String.class);
            Instant now = clock.instant();
            if (!"HS256".equals(signed.getHeader().getAlgorithm())
                    || subject == null || !ObjectId.isValid(subject)
                    || email == null || email.isBlank() || email.length() > 254
                    || sessionId == null || !sessionId.matches("[A-Za-z0-9_-]{43}")
                    || claims.getId() == null || claims.getId().isBlank()
                    || claims.getIssuedAt() == null || claims.getExpiration() == null
                    || claims.getIssuedAt().toInstant().isAfter(now)
                    || !claims.getExpiration().after(claims.getIssuedAt())
                    || role == null) { throw invalid(); }
            Role.valueOf(role);
            return new VerifiedToken(subject, sessionId);
        } catch (ExpiredJwtException exception) {
            throw new FlowSyncException(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException exception) {
            throw invalid();
        }
    }

    private FlowSyncException invalid() { return new FlowSyncException(ErrorCode.TOKEN_INVALID); }
    public record VerifiedToken(String userId, String sessionId) { }
    public record IssuedToken(String value, long expiresInSeconds) {
        @Override public String toString() { return "IssuedToken[redacted]"; }
    }
}
