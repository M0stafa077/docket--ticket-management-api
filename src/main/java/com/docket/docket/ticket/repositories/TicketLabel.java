package com.docket.docket.ticket.repositories;

import java.util.UUID;

import com.docket.docket.ticket.entities.Label;

public record TicketLabel(UUID ticketId, Label label) {
}
