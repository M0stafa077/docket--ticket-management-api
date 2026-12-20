package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class SystemLabelReadOnlyException extends BusinessRuleException {

    public SystemLabelReadOnlyException() {
        super("system_label_read_only", "System labels cannot be changed");
    }
}
