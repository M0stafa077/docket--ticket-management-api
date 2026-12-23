package com.docket.docket.ticket.dtos;

import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(
    @Size(max = Ticket.TITLE_MAX_LENGTH)
    @Pattern(regexp = TicketRules.TITLE_FORMAT, message = TicketRules.TITLE_MESSAGE)
    String title,

    @Size(max = Ticket.BODY_MAX_LENGTH)
    @Pattern(regexp = TicketRules.NO_NUL_FORMAT, message = TicketRules.NO_NUL_MESSAGE)
    String body,

    TicketStatus status,
    TicketPriority priority
) {

    @AssertTrue(message = TicketRules.MENTIONS_MESSAGE)
    boolean isBodyMentionsWithinLimit() {
        return MentionTokens.isWithinUserLimit(body);
    }

    @AssertTrue(message = TicketRules.TICKET_MENTIONS_MESSAGE)
    boolean isBodyTicketMentionsWithinLimit() {
        return MentionTokens.isWithinTicketLimit(body);
    }
}
