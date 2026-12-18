package com.docket.docket.tenant.events;

import java.util.UUID;

public record TenantMemberRemovedEvent(UUID tenantId, UUID userId) {
}
