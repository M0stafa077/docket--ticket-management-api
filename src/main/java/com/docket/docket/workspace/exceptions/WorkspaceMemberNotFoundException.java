package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class WorkspaceMemberNotFoundException extends NotFoundException {

    public WorkspaceMemberNotFoundException() {
        super("workspace_member_not_found", "Workspace member not found");
    }
}
