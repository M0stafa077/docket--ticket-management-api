package com.docket.docket.common.exceptions;

public non-sealed class UnauthorizedException extends DomainException {

    public UnauthorizedException(String code, String message) {
        super(code, message);
    }
}
