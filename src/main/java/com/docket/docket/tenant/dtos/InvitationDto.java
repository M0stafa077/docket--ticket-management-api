package com.docket.docket.tenant.dtos;

import java.time.Instant;
import java.util.UUID;

import com.docket.docket.tenant.enums.InvitationStatus;
import com.docket.docket.tenant.enums.TenantRole;

public record InvitationDto(
    UUID id,
    UUID tenantId,
    String tenantName,
    String email,
    TenantRole role,
    InvitationStatus status,
    Instant expiresAt
) {
}
