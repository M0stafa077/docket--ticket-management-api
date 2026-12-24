package com.docket.docket.workspace.events;

import java.util.UUID;

public record AccessReducedEvent(UUID workspaceId, UUID actorId) {
}
