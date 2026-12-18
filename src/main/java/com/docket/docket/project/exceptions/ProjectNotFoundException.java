package com.docket.docket.project.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class ProjectNotFoundException extends NotFoundException {

    public ProjectNotFoundException() {
        super("project_not_found", "Project not found");
    }
}
