package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.ForbiddenException;

public class WorkspaceAccessDeniedException extends ForbiddenException {

    public WorkspaceAccessDeniedException() {
        super("workspace_access_denied", "Insufficient workspace role");
    }
}
