package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class LabelNotFoundException extends NotFoundException {

    public LabelNotFoundException() {
        super("label_not_found", "Label not found");
    }
}
