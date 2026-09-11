package com.flowsync.security;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public final class UserPrincipal implements Principal {
    private final String id;
    private final String email;
    private final Role role;
    private final String sessionId;

    public UserPrincipal(String id, String email, Role role, String sessionId) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.role = Objects.requireNonNull(role);
        this.sessionId = Objects.requireNonNull(sessionId);
    }

    @Override public String getName() { return id; }
    public String getId() { return id; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getSessionId() { return sessionId; }
    public List<SimpleGrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.authority()));
    }
    @Override public String toString() { return "UserPrincipal[redacted]"; }
}
