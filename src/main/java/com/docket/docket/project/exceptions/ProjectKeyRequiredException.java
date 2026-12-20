package com.docket.docket.project.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class ProjectKeyRequiredException extends BusinessRuleException {

    public ProjectKeyRequiredException() {
        super("project_key_required", "Cannot derive a project key from the name, send a key");
    }
}
