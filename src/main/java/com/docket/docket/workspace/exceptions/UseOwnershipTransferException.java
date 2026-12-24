package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class UseOwnershipTransferException extends BusinessRuleException {

    public UseOwnershipTransferException() {
        super("use_ownership_transfer", "Use ownership transfer to change the owner");
    }
}
