package com.docket.docket.auth.exceptions;

import com.docket.docket.common.exceptions.UnauthorizedException;

public class InvalidRefreshTokenException extends UnauthorizedException {

    public InvalidRefreshTokenException() {
        super("invalid_refresh_token", "Invalid refresh token");
    }
}
