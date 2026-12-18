package com.docket.docket.common.exceptions;

public non-sealed class NotFoundException extends DomainException {

    public NotFoundException(String code, String message) {
        super(code, message);
    }
}
