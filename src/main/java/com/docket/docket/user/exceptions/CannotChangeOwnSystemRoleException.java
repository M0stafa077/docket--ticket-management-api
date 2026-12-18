package com.docket.docket.user.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class CannotChangeOwnSystemRoleException extends BusinessRuleException {

    public CannotChangeOwnSystemRoleException() {
        super("cannot_change_own_system_role", "You cannot change your own system role");
    }
}
