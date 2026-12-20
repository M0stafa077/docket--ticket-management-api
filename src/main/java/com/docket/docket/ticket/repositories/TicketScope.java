package com.docket.docket.ticket.repositories;

import java.util.UUID;

public sealed interface TicketScope {

    record InProject(UUID projectId) implements TicketScope {
    }

    record AssignedInTenant(UUID tenantId, UUID userId) implements TicketScope {
    }
}
