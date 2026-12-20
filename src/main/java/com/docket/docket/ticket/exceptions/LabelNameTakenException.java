package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class LabelNameTakenException extends ConflictException {

    public LabelNameTakenException() {
        super("label_name_taken", "A label with this name already exists in the project");
    }
}
