package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class OwnerCannotLeaveException extends BusinessRuleException {

    public OwnerCannotLeaveException() {
        super("owner_cannot_leave", "The owner must transfer ownership before leaving");
    }
}
