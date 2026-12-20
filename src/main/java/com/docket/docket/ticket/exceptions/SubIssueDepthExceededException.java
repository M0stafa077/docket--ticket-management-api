package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;
import com.docket.docket.ticket.entities.Ticket;

public class SubIssueDepthExceededException extends BusinessRuleException {

    public SubIssueDepthExceededException() {
        super("sub_issue_depth_exceeded", "Sub-issues can be at most " + Ticket.MAX_DEPTH + " levels deep");
    }
}
