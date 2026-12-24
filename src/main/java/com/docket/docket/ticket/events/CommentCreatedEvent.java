package com.docket.docket.ticket.events;

import java.util.List;
import java.util.UUID;

public record CommentCreatedEvent(
    UUID workspaceId,
    UUID projectId,
    UUID ticketId,
    UUID commentId,
    UUID actorId,
    UUID ticketCreatorId,
    UUID ticketAssigneeId,
    List<UUID> mentionedUserIds
) {
}
