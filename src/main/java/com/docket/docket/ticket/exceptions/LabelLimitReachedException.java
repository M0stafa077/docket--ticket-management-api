package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;
import com.docket.docket.ticket.entities.Label;

public class LabelLimitReachedException extends BusinessRuleException {

    public LabelLimitReachedException() {
        super("label_limit_reached", "A project can have at most " + Label.MAX_PER_PROJECT + " labels of its own");
    }
}
