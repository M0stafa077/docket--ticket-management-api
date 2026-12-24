package com.docket.docket.tenant.dtos;

import com.docket.docket.tenant.enums.TenantRole;

import jakarta.validation.constraints.NotNull;

public record RoleChangeRequest(@NotNull TenantRole role) {
}
