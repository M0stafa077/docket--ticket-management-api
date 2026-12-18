package com.docket.docket.tenant;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.tenant.dto.TenantDto;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.exceptions.TenantAccessDeniedException;
import com.docket.docket.tenant.exceptions.TenantNotFoundException;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.tenant.repositories.TenantRepository;
import com.docket.docket.user.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenants;
    private final TenantMembershipRepository memberships;

    @Transactional
    public TenantDto create(String name, User user) {
        Tenant tenant = tenants.save(Tenant.of(name, user));
        return memberships.save(TenantMembership.of(tenant, user, TenantRole.OWNER)).toTenantDto();
    }

    @Transactional(readOnly = true)
    public List<TenantDto> list(User user) {
        return memberships.findByUserId(user.getId()).stream()
            .map(TenantMembership::toTenantDto)
            .toList();
    }

    @Transactional
    public TenantDto rename(UUID tenantId, String name, User user) {
        TenantMembership membership = membershipOf(tenantId, user);
        if (membership.getRole() == TenantRole.MEMBER) {
            throw new TenantAccessDeniedException();
        }
        membership.getTenant().rename(name);
        return membership.toTenantDto();
    }

    @Transactional
    public void delete(UUID tenantId, User user) {
        TenantMembership membership = membershipOf(tenantId, user);
        if (membership.getRole() != TenantRole.OWNER) {
            throw new TenantAccessDeniedException();
        }
        tenants.delete(membership.getTenant());
    }

    private TenantMembership membershipOf(UUID tenantId, User user) {
        return memberships.findByTenantIdAndUserId(tenantId, user.getId())
            .orElseThrow(TenantNotFoundException::new);
    }
}
