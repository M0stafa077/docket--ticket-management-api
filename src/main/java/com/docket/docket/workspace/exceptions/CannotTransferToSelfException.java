package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class CannotTransferToSelfException extends BusinessRuleException {

    public CannotTransferToSelfException() {
        super("cannot_transfer_to_self", "Cannot transfer ownership to yourself");
    }
}
