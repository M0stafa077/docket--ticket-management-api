package com.docket.docket.common.exceptions;

public non-sealed class BusinessRuleException extends DomainException {

    public BusinessRuleException(String code, String message) {
        super(code, message);
    }
}
