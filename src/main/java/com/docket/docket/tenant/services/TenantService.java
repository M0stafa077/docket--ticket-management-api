package com.docket.docket.tenant.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.entities.Tenant;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.exceptions.TenantNotFoundException;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.tenant.repositories.TenantRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;
import com.docket.docket.user.exceptions.UserNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenants;
    private final TenantMembershipRepository memberships;
    private final UserRepository users;

    @Transactional
    public TenantDto create(String name, User user) {
        Tenant tenant = tenants.save(Tenant.of(name, user));
        return memberships.save(TenantMembership.of(tenant, user, TenantRole.OWNER)).toTenantDto();
    }

    @Transactional(readOnly = true)
    public List<TenantDto> list(User user) {
        return tenantsOf(user.getId());
    }

    @Transactional(readOnly = true)
    public List<TenantDto> listForUser(UUID userId) {
        if (!users.existsById(userId)) {
            throw new UserNotFoundException();
        }
        return tenantsOf(userId);
    }

    private List<TenantDto> tenantsOf(UUID userId) {
        return memberships.findByUserId(userId).stream()
            .map(TenantMembership::toTenantDto)
            .toList();
    }

    @Transactional
    public TenantDto rename(UUID tenantId, String name, User user) {
        TenantMembership membership = membershipOf(tenantId, user);
        membership.require(TenantPermission.RENAME_TENANT);
        membership.getTenant().rename(name);
        return membership.toTenantDto();
    }

    @Transactional
    public void delete(UUID tenantId, User user) {
        TenantMembership membership = membershipOf(tenantId, user);
        membership.require(TenantPermission.DELETE_TENANT);
        tenants.delete(membership.getTenant());
    }

    private TenantMembership membershipOf(UUID tenantId, User user) {
        return memberships.findByTenantIdAndUserId(tenantId, user.getId())
            .orElseThrow(TenantNotFoundException::new);
    }
}
