package com.docket.docket.project.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class ProjectKeyTakenException extends ConflictException {

    public ProjectKeyTakenException() {
        super("project_key_taken", "Project key is already taken in this workspace");
    }
}
