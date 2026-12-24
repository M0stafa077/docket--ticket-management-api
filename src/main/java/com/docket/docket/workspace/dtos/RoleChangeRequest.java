package com.docket.docket.workspace.dtos;

import com.docket.docket.workspace.enums.WorkspaceRole;

import jakarta.validation.constraints.NotNull;

public record RoleChangeRequest(@NotNull WorkspaceRole role) {
}
