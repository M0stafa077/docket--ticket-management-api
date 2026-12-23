package com.docket.docket.ticket.dtos;

import java.time.LocalDate;

final class TicketRules {

    static final String TITLE_FORMAT = "(?U)(?=\\s*\\S)\\P{Cntrl}*";
    static final String TITLE_MESSAGE = "must not be blank and must not contain control characters";
    static final String NO_NUL_FORMAT = "[^\\x00]*";
    static final String NO_NUL_MESSAGE = "must not contain NUL characters";
    static final String DUE_DATE_MESSAGE = "year must be between 1 and 9999";
    static final String MENTIONS_MESSAGE = "must mention at most " + MentionTokens.MAX_USERS + " users";
    static final String TICKET_MENTIONS_MESSAGE = "must mention at most " + MentionTokens.MAX_TICKETS + " tickets";

    private TicketRules() {
    }

    static boolean isDueDateInRange(LocalDate dueDate) {
        return dueDate == null || (dueDate.getYear() >= 1 && dueDate.getYear() <= 9999);
    }
}
