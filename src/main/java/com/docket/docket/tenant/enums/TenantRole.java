package com.docket.docket.tenant.enums;

import java.util.EnumSet;
import java.util.Set;

public enum TenantRole {
    OWNER(EnumSet.allOf(TenantPermission.class)),
    ADMIN(EnumSet.of(
        TenantPermission.RENAME_TENANT,
        TenantPermission.INVITE_MEMBERS,
        TenantPermission.REMOVE_MEMBERS,
        TenantPermission.MANAGE_GROUPS,
        TenantPermission.MANAGE_PROJECTS,
        TenantPermission.VIEW_ALL_PROJECTS,
        TenantPermission.DELETE_TICKETS
    )),
    MEMBER(EnumSet.noneOf(TenantPermission.class));

    private final Set<TenantPermission> permissions;

    TenantRole(Set<TenantPermission> permissions) {
        this.permissions = permissions;
    }

    public boolean can(TenantPermission permission) {
        return permissions.contains(permission);
    }
}
