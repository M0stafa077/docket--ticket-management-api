package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.ForbiddenException;

public class TenantAccessDeniedException extends ForbiddenException {

    public TenantAccessDeniedException() {
        super("tenant_access_denied", "Insufficient tenant role");
    }
}
