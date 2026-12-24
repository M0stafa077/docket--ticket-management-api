package com.docket.docket.tenant.enums;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

public enum TenantRole {
    OWNER(EnumSet.allOf(TenantPermission.class)),
    ADMIN(EnumSet.of(
        TenantPermission.RENAME_TENANT,
        TenantPermission.INVITE_MEMBERS,
        TenantPermission.REMOVE_MEMBERS,
        TenantPermission.MANAGE_GROUPS,
        TenantPermission.MANAGE_PROJECTS,
        TenantPermission.VIEW_ALL_PROJECTS,
        TenantPermission.DELETE_TICKETS,
        TenantPermission.DELETE_ANY_COMMENT,
        TenantPermission.MANAGE_LABELS
    )),
    MEMBER(EnumSet.noneOf(TenantPermission.class));

    private final Set<TenantPermission> permissions;

    TenantRole(Set<TenantPermission> permissions) {
        this.permissions = permissions;
    }

    public static Set<TenantRole> allWith(TenantPermission permission) {
        return Arrays.stream(values())
            .filter(role -> role.can(permission))
            .collect(Collectors.toUnmodifiableSet());
    }

    public boolean can(TenantPermission permission) {
        return permissions.contains(permission);
    }
}
