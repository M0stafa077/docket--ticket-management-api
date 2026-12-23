package com.docket.docket.ticket.events;

import java.util.UUID;

public record TicketAssignedEvent(UUID tenantId, UUID projectId, UUID ticketId, UUID actorId, UUID assigneeId) {
}
