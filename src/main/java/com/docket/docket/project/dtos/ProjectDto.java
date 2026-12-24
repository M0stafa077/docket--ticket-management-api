package com.docket.docket.project.dtos;

import java.util.UUID;

public record ProjectDto(UUID id, UUID workspaceId, String name, String slug, String key) {
}
