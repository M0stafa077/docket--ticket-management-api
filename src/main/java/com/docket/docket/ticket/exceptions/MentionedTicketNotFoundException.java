package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class MentionedTicketNotFoundException extends BusinessRuleException {

    public MentionedTicketNotFoundException() {
        super("mentioned_ticket_not_found", "A mentioned ticket does not exist in the project");
    }
}
