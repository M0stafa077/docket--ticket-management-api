package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class AlreadyTenantMemberException extends ConflictException {

    public AlreadyTenantMemberException() {
        super("already_tenant_member", "User is already a tenant member");
    }
}
