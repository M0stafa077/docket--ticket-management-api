package com.docket.docket.plan.exceptions;

import com.docket.docket.common.exceptions.ForbiddenException;

public class WorkspaceReadOnlyException extends ForbiddenException {

    public WorkspaceReadOnlyException() {
        super("workspace_read_only", "Read-only: the owner is over a plan limit");
    }
}
