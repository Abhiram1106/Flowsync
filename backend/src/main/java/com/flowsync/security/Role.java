package com.flowsync.security;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMIN(EnumSet.allOf(Permission.class)),
    USER(EnumSet.complementOf(EnumSet.of(Permission.MANAGE_USERS,
            Permission.VIEW_AUDIT, Permission.VIEW_SYSTEM_HEALTH)));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public Set<Permission> permissions() { return permissions; }
    public boolean allows(Permission permission) { return permissions.contains(permission); }
    public String authority() { return "ROLE_" + name(); }
}
