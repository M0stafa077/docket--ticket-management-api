package com.docket.docket.auth.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class EmailAlreadyRegisteredException extends ConflictException {

    public EmailAlreadyRegisteredException() {
        super("email_already_registered", "Email already registered");
    }
}
