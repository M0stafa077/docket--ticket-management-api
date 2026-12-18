package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class UserNotInTenantException extends BusinessRuleException {

    public UserNotInTenantException() {
        super("user_not_in_tenant", "User is not a member of the tenant");
    }
}
