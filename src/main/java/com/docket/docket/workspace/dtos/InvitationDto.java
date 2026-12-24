package com.docket.docket.workspace.dtos;

import java.time.Instant;
import java.util.UUID;

import com.docket.docket.workspace.enums.InvitationStatus;
import com.docket.docket.workspace.enums.WorkspaceRole;

public record InvitationDto(
    UUID id,
    UUID workspaceId,
    String workspaceName,
    String email,
    WorkspaceRole role,
    InvitationStatus status,
    Instant expiresAt
) {
}
