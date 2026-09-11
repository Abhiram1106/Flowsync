package com.flowsync.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flowsync.common.BaseDocument;
import com.flowsync.security.Role;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("users")
public class User extends BaseDocument {
    private String name;
    private String email;
    @JsonIgnore private String passwordHash;
    private Role role = Role.USER;
    private boolean enabled = true;
    private Instant lastLoginAt;
    @JsonIgnore private boolean bootstrapAdmin;
    @JsonIgnore private List<RefreshSession> refreshSessions = new ArrayList<>();

    @Getter @Setter
    public static class RefreshSession {
        private String familyId;
        private String tokenHash;
        private Instant issuedAt;
        private Instant expiresAt;
        private List<String> usedTokenHashes = new ArrayList<>();

        public boolean activeAt(Instant now) {
            return expiresAt != null && expiresAt.isAfter(now);
        }
    }
}
