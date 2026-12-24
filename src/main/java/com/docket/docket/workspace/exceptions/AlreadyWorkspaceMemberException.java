package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class AlreadyWorkspaceMemberException extends ConflictException {

    public AlreadyWorkspaceMemberException() {
        super("already_workspace_member", "User is already a workspace member");
    }
}
