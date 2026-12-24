package com.docket.docket.ticket.events;

import java.util.List;
import java.util.UUID;

public record UsersMentionedEvent(
    UUID workspaceId,
    UUID projectId,
    UUID ticketId,
    UUID commentId,
    UUID actorId,
    List<UUID> userIds
) {
}
