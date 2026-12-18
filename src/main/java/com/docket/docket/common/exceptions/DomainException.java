package com.docket.docket.common.exceptions;

import lombok.Getter;

@Getter
public abstract sealed class DomainException extends RuntimeException
    permits NotFoundException, ConflictException, 
    UnauthorizedException, ForbiddenException, 
    BusinessRuleException {

    private final String code;

    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }
}
