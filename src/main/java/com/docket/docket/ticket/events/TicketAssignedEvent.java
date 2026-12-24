package com.docket.docket.ticket.events;

import java.util.UUID;

public record TicketAssignedEvent(UUID workspaceId, UUID projectId, UUID ticketId, UUID actorId, UUID assigneeId) {
}
