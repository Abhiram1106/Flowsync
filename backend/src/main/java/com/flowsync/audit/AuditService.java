package com.flowsync.audit;

import com.flowsync.common.CorrelationIdFilter;
import com.flowsync.common.Redactor;
import com.flowsync.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private static final Set<String> ALLOWED_METADATA = Set.of("reason", "previousRole", "newRole",
            "enabled", "previousState", "newState", "pipelineCount", "runCount", "automatic");
    private final MongoTemplate mongo;
    private final Redactor redactor;

    public AuditService(MongoTemplate mongo, Redactor redactor) {
        this.mongo = mongo;
        this.redactor = redactor;
    }

    public void record(UserPrincipal actor, AuditLog.Action action, String resourceType, String resourceId,
                       Map<String, ?> metadata, AuditLog.Outcome outcome, HttpServletRequest request) {
        AuditLog log = new AuditLog();
        if (actor != null) { log.setActorId(actor.getId()); log.setActorEmail(actor.getEmail()); }
        log.setAction(action);
        log.setOutcome(outcome);
        log.setResourceType(redactor.text(resourceType, 80));
        log.setResourceId(redactor.text(resourceId, 80));
        if (request != null) {
            log.setIpAddress(request.getRemoteAddr());
            log.setUserAgent(redactor.text(request.getHeader("User-Agent"), 300));
            log.setCorrelationId(CorrelationIdFilter.correlationId(request));
        }
        Map<String, Object> allowed = new LinkedHashMap<>();
        if (metadata != null) {
            metadata.forEach((key, value) -> {
                if (ALLOWED_METADATA.contains(key)) { allowed.put(key, value); }
            });
        }
        log.setMetadata(redactor.document(allowed));
        mongo.insert(log);
    }
}
