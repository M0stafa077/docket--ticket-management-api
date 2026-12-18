package com.docket.docket.tenant.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.exceptions.TenantNotFoundException;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TenantAccess {

    private final TenantMembershipRepository memberships;

    public TenantMembership membershipOf(UUID tenantId, User user) {
        return memberships.findByTenantIdAndUserId(tenantId, user.getId())
            .orElseThrow(TenantNotFoundException::new);
    }

    public TenantMembership require(UUID tenantId, User user, TenantPermission permission) {
        return membershipOf(tenantId, user).require(permission);
    }
}
