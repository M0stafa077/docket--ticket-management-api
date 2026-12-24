package com.docket.docket.workspace.dtos;

import java.time.Instant;
import java.util.UUID;

public record AdminWorkspaceDto(UUID id, String name, Instant createdAt) {
}
