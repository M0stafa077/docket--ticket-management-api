package com.docket.docket.notification.dtos;

import java.time.Instant;
import java.util.UUID;

import com.docket.docket.notification.enums.NotificationType;
import com.docket.docket.user.dtos.UserSummaryDto;

public record NotificationDto(
    UUID id,
    NotificationType type,
    UserSummaryDto actor,
    NotificationProjectDto project,
    NotificationTicketDto ticket,
    UUID commentId,
    Instant readAt,
    Instant createdAt
) {
}
