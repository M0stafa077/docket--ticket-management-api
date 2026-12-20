package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class ParentCycleException extends BusinessRuleException {

    public ParentCycleException() {
        super("parent_cycle", "The parent is the ticket itself or one of its sub-issues");
    }
}
