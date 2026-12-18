package com.docket.docket.tenant.dtos;

import java.util.UUID;

import com.docket.docket.tenant.enums.TenantRole;

public record TenantMemberDto(
    UUID userId,
    String firstName,
    String lastName,
    String email,
    TenantRole role
) { }
