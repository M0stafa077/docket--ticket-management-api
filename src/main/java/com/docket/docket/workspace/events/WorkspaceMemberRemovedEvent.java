package com.docket.docket.workspace.events;

import java.util.UUID;

public record WorkspaceMemberRemovedEvent(UUID workspaceId, UUID userId) {
}
