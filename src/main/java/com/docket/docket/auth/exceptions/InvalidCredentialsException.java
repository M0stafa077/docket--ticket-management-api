package com.docket.docket.auth.exceptions;

import com.docket.docket.common.exceptions.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {

    public InvalidCredentialsException() {
        super("invalid_credentials", "Invalid email or password");
    }
}
