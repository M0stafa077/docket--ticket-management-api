package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class NewOwnerPlanLimitException extends BusinessRuleException {

    public NewOwnerPlanLimitException() {
        super("new_owner_plan_limit", "The workspace does not fit the plan of the new owner");
    }
}
