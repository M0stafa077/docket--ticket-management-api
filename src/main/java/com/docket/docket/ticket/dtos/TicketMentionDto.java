package com.docket.docket.ticket.dtos;

import java.util.UUID;

import com.docket.docket.ticket.enums.TicketStatus;

public record TicketMentionDto(UUID id, int number, String key, String title, TicketStatus status) {
}
