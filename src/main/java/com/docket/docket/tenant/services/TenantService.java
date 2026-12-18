package com.docket.docket.tenant.services;

import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.AdminTenantDto;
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

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final TenantRepository tenants;
    private final TenantMembershipRepository memberships;
    private final UserRepository users;
    private final TenantAccess access;

    @Transactional
    public TenantDto create(String name, User user) {
        Tenant tenant = tenants.save(Tenant.of(name, user));
        return memberships.save(TenantMembership.of(tenant, user, TenantRole.OWNER)).toTenantDto();
    }

    @Transactional(readOnly = true)
    public PageDto<TenantDto> list(User user, PageQuery page) {
        return tenantsOf(user.getId(), page);
    }

    @Transactional(readOnly = true)
    public PageDto<TenantDto> listForUser(UUID userId, PageQuery page) {
        if (!users.existsById(userId)) {
            throw new UserNotFoundException();
        }
        return tenantsOf(userId, page);
    }

    @Transactional(readOnly = true)
    public PageDto<AdminTenantDto> listAll(PageQuery page) {
        return PageDto.of(tenants.findAll(page.toPageable(BY_CREATED_AT)).map(Tenant::toAdminDto));
    }

    @Transactional(readOnly = true)
    public void requireExists(UUID tenantId) {
        if (!tenants.existsById(tenantId)) {
            throw new TenantNotFoundException();
        }
    }

    private PageDto<TenantDto> tenantsOf(UUID userId, PageQuery page) {
        return PageDto.of(memberships.findByUserId(userId, page.toPageable(BY_CREATED_AT))
            .map(TenantMembership::toTenantDto));
    }

    @Transactional
    public TenantDto rename(UUID tenantId, String name, User user) {
        TenantMembership membership = access.require(tenantId, user, TenantPermission.RENAME_TENANT);
        membership.getTenant().rename(name);
        return membership.toTenantDto();
    }

    @Transactional
    public void delete(UUID tenantId, User user) {
        TenantMembership membership = access.require(tenantId, user, TenantPermission.DELETE_TENANT);
        tenants.delete(membership.getTenant());
    }
}
