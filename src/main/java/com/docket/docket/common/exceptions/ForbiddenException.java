package com.docket.docket.common.exceptions;

public non-sealed class ForbiddenException extends DomainException {

    public ForbiddenException(String code, String message) {
        super(code, message);
    }
}
