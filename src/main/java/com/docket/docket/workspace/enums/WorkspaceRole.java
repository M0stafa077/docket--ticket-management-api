package com.docket.docket.workspace.enums;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

public enum WorkspaceRole {
    OWNER(EnumSet.allOf(WorkspacePermission.class)),
    ADMIN(EnumSet.of(
        WorkspacePermission.RENAME_WORKSPACE,
        WorkspacePermission.INVITE_MEMBERS,
        WorkspacePermission.REMOVE_MEMBERS,
        WorkspacePermission.MANAGE_GROUPS,
        WorkspacePermission.MANAGE_PROJECTS,
        WorkspacePermission.VIEW_ALL_PROJECTS,
        WorkspacePermission.DELETE_TICKETS,
        WorkspacePermission.DELETE_ANY_COMMENT,
        WorkspacePermission.MANAGE_LABELS
    )),
    MEMBER(EnumSet.noneOf(WorkspacePermission.class));

    private final Set<WorkspacePermission> permissions;

    WorkspaceRole(Set<WorkspacePermission> permissions) {
        this.permissions = permissions;
    }

    public static Set<WorkspaceRole> allWith(WorkspacePermission permission) {
        return Arrays.stream(values())
            .filter(role -> role.can(permission))
            .collect(Collectors.toUnmodifiableSet());
    }

    public boolean can(WorkspacePermission permission) {
        return permissions.contains(permission);
    }
}
