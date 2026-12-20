package com.docket.docket.tenant.events;

import java.util.UUID;

public record AccessReducedEvent(UUID tenantId, UUID actorId) {
}
