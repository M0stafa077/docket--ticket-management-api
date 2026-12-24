package com.docket.docket.group.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class GroupNameTakenException extends ConflictException {

    public GroupNameTakenException() {
        super("group_name_taken", "Group name is already taken in this workspace");
    }
}
