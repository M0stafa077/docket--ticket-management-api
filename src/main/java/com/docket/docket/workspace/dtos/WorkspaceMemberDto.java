package com.docket.docket.workspace.dtos;

import java.util.UUID;

import com.docket.docket.workspace.enums.WorkspaceRole;

public record WorkspaceMemberDto(
    UUID userId,
    String firstName,
    String lastName,
    String email,
    WorkspaceRole role
) { }
