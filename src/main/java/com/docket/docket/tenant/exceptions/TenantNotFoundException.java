package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class TenantNotFoundException extends NotFoundException {

    public TenantNotFoundException() {
        super("tenant_not_found", "Tenant not found");
    }
}
