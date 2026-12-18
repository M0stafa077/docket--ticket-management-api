package com.docket.docket.auth.exceptions;

import com.docket.docket.common.exceptions.UnauthorizedException;

public class AuthenticationRequiredException extends UnauthorizedException {

    public AuthenticationRequiredException() {
        super("authentication_required", "Authentication required");
    }
}
