package com.flowsync.auth;

import com.flowsync.audit.AuditLog;
import com.flowsync.audit.AuditService;
import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.CryptoService;
import com.flowsync.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class RefreshSessionService {
    private static final int MAXIMUM_CAS_ATTEMPTS = 5;
    private final MongoTemplate mongo;
    private final CryptoService crypto;
    private final FlowSyncProperties properties;
    private final Clock clock;
    private final AuditService audit;
    private final ApplicationEventPublisher events;

    public RefreshSessionService(MongoTemplate mongo, CryptoService crypto, FlowSyncProperties properties,
                                 Clock clock, AuditService audit, ApplicationEventPublisher events) {
        this.mongo = mongo;
        this.crypto = crypto;
        this.properties = properties;
        this.clock = clock;
        this.audit = audit;
        this.events = events;
    }

    public Grant open(String userId) {
        String token = crypto.randomToken();
        String familyId = crypto.randomToken();
        Instant now = clock.instant();
        Instant expiry = now.plusMillis(properties.getAuth().getRefreshTokenTtlMs());
        for (int attempt = 0; attempt < MAXIMUM_CAS_ATTEMPTS; attempt++) {
            User user = mongo.findById(userId, User.class);
            if (user == null || !user.isEnabled()) { throw invalid(); }
            List<User.RefreshSession> sessions = new ArrayList<>(user.getRefreshSessions().stream()
                    .filter(session -> session.activeAt(now))
                    .sorted(Comparator.comparing(User.RefreshSession::getIssuedAt)).toList());
            List<String> evicted = new ArrayList<>();
            while (sessions.size() >= properties.getAuth().getMaximumRefreshSessions()) {
                evicted.add(sessions.removeFirst().getFamilyId());
            }
            User.RefreshSession session = new User.RefreshSession();
            session.setFamilyId(familyId);
            session.setTokenHash(crypto.sha256(token));
            session.setIssuedAt(now);
            session.setExpiresAt(expiry);
            sessions.add(session);
            User saved = replaceSessions(user, sessions, now, true);
            if (saved != null) {
                evicted.forEach(id -> events.publishEvent(new SessionRevoked(userId, id)));
                return new Grant(saved, token, familyId, expiry);
            }
        }
        throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);
    }

    public Grant rotate(String token, HttpServletRequest request) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) { throw invalid(); }
        String hash = crypto.sha256(token);
        for (int attempt = 0; attempt < MAXIMUM_CAS_ATTEMPTS; attempt++) {
            Query lookup = Query.query(new Criteria().orOperator(
                    Criteria.where("refreshSessions.tokenHash").is(hash),
                    Criteria.where("refreshSessions.usedTokenHashes").is(hash)));
            User user = mongo.findOne(lookup, User.class);
            if (user == null || !user.isEnabled()) { throw invalid(); }
            Instant now = clock.instant();
            User.RefreshSession current = null;
            for (User.RefreshSession session : user.getRefreshSessions()) {
                if (session.getUsedTokenHashes().stream().anyMatch(used -> crypto.constantTimeHashEquals(used, hash))) {
                    revoke(user.getId(), session.getFamilyId());
                    audit.record(principal(user, session.getFamilyId()), AuditLog.Action.REFRESH_REPLAY,
                            "USER", user.getId(), Map.of("reason", "refresh_reuse"), AuditLog.Outcome.FAILURE, request);
                    throw invalid();
                }
                if (crypto.constantTimeHashEquals(session.getTokenHash(), hash)) { current = session; }
            }
            if (current == null || !current.activeAt(now)) { throw invalid(); }
            if (current.getUsedTokenHashes().size() >= properties.getAuth().getMaximumRefreshRotations()) {
                revoke(user.getId(), current.getFamilyId());
                throw invalid();
            }
            String nextToken = crypto.randomToken();
            current.getUsedTokenHashes().add(hash);
            current.setTokenHash(crypto.sha256(nextToken));
            User saved = replaceSessions(user, user.getRefreshSessions(), now, false);
            if (saved != null) {
                return new Grant(saved, nextToken, current.getFamilyId(), current.getExpiresAt());
            }
        }
        throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);
    }

    public void revoke(String userId, String familyId) {
        mongo.updateFirst(Query.query(Criteria.where("id").is(userId)),
                new Update().pull("refreshSessions", new Document("familyId", familyId))
                        .set("updatedAt", clock.instant()).inc("version", 1L), User.class);
        events.publishEvent(new SessionRevoked(userId, familyId));
    }

    public boolean isActive(User user, String familyId) {
        return user.isEnabled() && user.getRefreshSessions().stream()
                .anyMatch(session -> familyId.equals(session.getFamilyId()) && session.activeAt(clock.instant()));
    }

    private User replaceSessions(User user, List<User.RefreshSession> sessions, Instant now, boolean login) {
        Query compare = Query.query(Criteria.where("id").is(user.getId())
                .and("version").is(user.getVersion()).and("enabled").is(true));
        Update update = new Update().set("refreshSessions", sessions).set("updatedAt", now).inc("version", 1L);
        if (login) { update.set("lastLoginAt", now); }
        return mongo.findAndModify(compare, update, FindAndModifyOptions.options().returnNew(true), User.class);
    }

    public static UserPrincipal principal(User user, String familyId) {
        return new UserPrincipal(user.getId(), user.getEmail(), user.getRole(), familyId);
    }

    private FlowSyncException invalid() { return new FlowSyncException(ErrorCode.REFRESH_TOKEN_INVALID); }

    public record Grant(User user, String refreshToken, String familyId, Instant expiresAt) {
        @Override public String toString() { return "Grant[redacted]"; }
    }

    /** Batch 6 consumes revocation events to close sockets bound to this session family. */
    public record SessionRevoked(String userId, String familyId) { }
}
