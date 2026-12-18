package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class InvalidInvitationRoleException extends BusinessRuleException {

    public InvalidInvitationRoleException() {
        super("invalid_invitation_role", "Nobody can be invited as owner");
    }
}
