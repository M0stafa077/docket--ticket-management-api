package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class ParentNotFoundException extends NotFoundException {

    public ParentNotFoundException() {
        super("parent_not_found", "Parent ticket not found");
    }
}
