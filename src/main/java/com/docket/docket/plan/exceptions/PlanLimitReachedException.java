package com.docket.docket.plan.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;
import com.docket.docket.plan.enums.PlanLimit;

public class PlanLimitReachedException extends BusinessRuleException {

    public PlanLimitReachedException(PlanLimit limit, int max) {
        super("plan_limit_reached", "Plan limit reached: " + limit.getLabel() + " (maximum " + max + ")");
    }
}
