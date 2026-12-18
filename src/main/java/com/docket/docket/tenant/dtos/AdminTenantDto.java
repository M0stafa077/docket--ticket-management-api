package com.docket.docket.tenant.dtos;

import java.time.Instant;
import java.util.UUID;

public record AdminTenantDto(UUID id, String name, Instant createdAt) {
}
