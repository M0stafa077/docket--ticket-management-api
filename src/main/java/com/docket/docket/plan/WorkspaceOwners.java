package com.docket.docket.plan;

import java.util.Optional;
import java.util.UUID;

public interface WorkspaceOwners {

    Optional<UUID> ownerOf(UUID workspaceId);

    boolean isMember(UUID workspaceId, UUID userId);
}
