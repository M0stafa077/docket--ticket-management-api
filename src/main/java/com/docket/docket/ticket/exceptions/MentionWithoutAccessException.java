package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class MentionWithoutAccessException extends BusinessRuleException {

    public MentionWithoutAccessException() {
        super("mention_without_access", "A mentioned user does not have access to the project");
    }
}
