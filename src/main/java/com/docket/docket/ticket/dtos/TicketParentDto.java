package com.docket.docket.ticket.dtos;

import java.util.UUID;

import com.docket.docket.ticket.enums.TicketStatus;

public record TicketParentDto(UUID id, String title, TicketStatus status) {
}
