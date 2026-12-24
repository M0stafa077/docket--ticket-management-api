package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class WorkspaceNotFoundException extends NotFoundException {

    public WorkspaceNotFoundException() {
        super("workspace_not_found", "Workspace not found");
    }
}
