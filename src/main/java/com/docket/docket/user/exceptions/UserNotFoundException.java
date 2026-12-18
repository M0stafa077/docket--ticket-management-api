package com.docket.docket.user.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException() {
        super("user_not_found", "User not found");
    }
}
