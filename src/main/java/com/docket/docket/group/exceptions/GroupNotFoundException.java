package com.docket.docket.group.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class GroupNotFoundException extends NotFoundException {

    public GroupNotFoundException() {
        super("group_not_found", "Group not found");
    }
}
