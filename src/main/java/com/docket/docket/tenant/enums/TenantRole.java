package com.docket.docket.tenant.enums;

import java.util.EnumSet;
import java.util.Set;

public enum TenantRole {
    OWNER(EnumSet.allOf(TenantPermission.class)),
    ADMIN(EnumSet.of(TenantPermission.RENAME_TENANT)),
    MEMBER(EnumSet.noneOf(TenantPermission.class));

    private final Set<TenantPermission> permissions;

    TenantRole(Set<TenantPermission> permissions) {
        this.permissions = permissions;
    }

    public boolean can(TenantPermission permission) {
        return permissions.contains(permission);
    }
}
