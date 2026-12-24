package com.docket.docket.project.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class ProjectSlugTakenException extends ConflictException {

    public ProjectSlugTakenException() {
        super("project_slug_taken", "Project slug is already taken in this workspace");
    }
}
