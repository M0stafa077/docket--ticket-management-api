package com.docket.docket.tenant.dto;

import java.util.UUID;

import com.docket.docket.tenant.enums.TenantRole;

public record TenantDto(UUID id, String name, TenantRole role) {
}
