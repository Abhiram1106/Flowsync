package com.flowsync.audit;

import com.flowsync.common.BaseDocument;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("audit_logs")
public class AuditLog extends BaseDocument {
    private String actorId;
    private String actorEmail;
    private Action action;
    private String resourceType;
    private String resourceId;
    private String ipAddress;
    private String userAgent;
    private String correlationId;
    private Map<String, Object> metadata;
    private Outcome outcome;

    public enum Outcome { SUCCESS, FAILURE }
    public enum Action {
        REGISTER, LOGIN, LOGOUT, REFRESH, REFRESH_REPLAY,
        PROJECT_CREATE, PROJECT_UPDATE, PROJECT_DELETE,
        PIPELINE_CREATE, PIPELINE_UPDATE, PIPELINE_DELETE, SECRET_ROTATE,
        INCIDENT_CREATE, INCIDENT_ACKNOWLEDGE, INCIDENT_RESOLVE, INCIDENT_NOTE,
        USER_ROLE_CHANGE, USER_STATUS_CHANGE, WEBHOOK_REJECTED, SESSION_REVOKE
    }
}
