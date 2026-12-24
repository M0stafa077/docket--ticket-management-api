package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class UserNotInWorkspaceException extends BusinessRuleException {

    public UserNotInWorkspaceException() {
        super("user_not_in_workspace", "User is not a member of the workspace");
    }
}
