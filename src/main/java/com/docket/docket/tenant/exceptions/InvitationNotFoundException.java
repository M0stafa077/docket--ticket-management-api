package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class InvitationNotFoundException extends NotFoundException {

    public InvitationNotFoundException() {
        super("invitation_not_found", "Invitation not found");
    }
}
