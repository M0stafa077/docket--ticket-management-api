package com.docket.docket.workspace.exceptions;

import com.docket.docket.common.exceptions.ConflictException;

public class InvitationAlreadyPendingException extends ConflictException {

    public InvitationAlreadyPendingException() {
        super("invitation_already_pending", "An open invitation already exists for this email");
    }
}
