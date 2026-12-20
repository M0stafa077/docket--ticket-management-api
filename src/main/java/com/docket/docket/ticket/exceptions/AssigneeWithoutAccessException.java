package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class AssigneeWithoutAccessException extends BusinessRuleException {

    public AssigneeWithoutAccessException() {
        super("assignee_without_access", "Assignee does not have access to the project");
    }
}
