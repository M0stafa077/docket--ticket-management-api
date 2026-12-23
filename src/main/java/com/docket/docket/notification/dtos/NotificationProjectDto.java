package com.docket.docket.notification.dtos;

import java.util.UUID;

public record NotificationProjectDto(UUID id, String name, String slug, String key) {
}
