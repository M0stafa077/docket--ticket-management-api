package com.docket.docket.tenant.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class TenantMemberNotFoundException extends NotFoundException {

    public TenantMemberNotFoundException() {
        super("tenant_member_not_found", "Tenant member not found");
    }
}
