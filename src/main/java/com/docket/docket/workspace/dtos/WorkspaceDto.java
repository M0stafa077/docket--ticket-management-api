package com.docket.docket.workspace.dtos;

import java.util.UUID;

import com.docket.docket.workspace.enums.WorkspaceRole;

public record WorkspaceDto(UUID id, String name, WorkspaceRole role) {
}
