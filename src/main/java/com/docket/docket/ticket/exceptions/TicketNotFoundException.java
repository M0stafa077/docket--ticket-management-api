package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class TicketNotFoundException extends NotFoundException {

    public TicketNotFoundException() {
        super("ticket_not_found", "Ticket not found");
    }
}
