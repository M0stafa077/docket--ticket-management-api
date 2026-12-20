package com.docket.docket.ticket.enums;

import java.util.Set;

public enum TicketStatus {
    BACKLOG,
    TODO,
    IN_PROGRESS,
    DONE,
    CANCELLED;

    public static final Set<TicketStatus> OPEN = Set.of(BACKLOG, TODO, IN_PROGRESS);

    public boolean isOpen() {
        return OPEN.contains(this);
    }
}
