package com.docket.docket.common.exceptions;

public non-sealed class ConflictException extends DomainException {

    public ConflictException(String code, String message) {
        super(code, message);
    }
}
