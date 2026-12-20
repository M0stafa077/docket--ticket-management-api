package com.docket.docket.ticket.dtos;

import java.util.List;
import java.util.UUID;

import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;

public record MyTicketFilter(
    String q,
    List<TicketStatus> status,
    List<TicketPriority> priority,
    List<UUID> labelId
) {

    public TicketFilter toTicketFilter() {
        return new TicketFilter(q, status, priority, null, false, labelId);
    }
}
