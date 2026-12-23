package com.docket.docket.notification.dtos;

import java.util.UUID;

import com.docket.docket.ticket.enums.TicketStatus;

public record NotificationTicketDto(UUID id, int number, String key, String title, TicketStatus status) {
}
