package com.docket.docket.project.events;

import java.util.List;
import java.util.UUID;

public record ProjectMembersAddedEvent(UUID workspaceId, UUID projectId, UUID actorId, List<UUID> userIds) {
}
