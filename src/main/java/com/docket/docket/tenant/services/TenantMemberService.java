package com.docket.docket.tenant.services;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.exceptions.TenantMemberNotFoundException;
import com.docket.docket.tenant.exceptions.UseOwnershipTransferException;
import com.docket.docket.tenant.exceptions.UserNotInTenantException;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.tenant.repositories.TenantRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantMemberService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final TenantRepository tenants;
    private final TenantMembershipRepository memberships;
    private final TenantAccess access;

    @Transactional(readOnly = true)
    public PageDto<TenantMemberDto> list(UUID tenantId, PageQuery page, User user) {
        access.membershipOf(tenantId, user);
        return PageDto.of(memberships.findByTenantId(tenantId, page.toPageable(BY_CREATED_AT))
            .map(TenantMembership::toMemberDto));
    }

    @Transactional
    public TenantMemberDto changeRole(UUID tenantId, UUID userId, TenantRole role, User user) {
        tenants.lockById(tenantId);
        access.require(tenantId, user, TenantPermission.CHANGE_MEMBER_ROLE);
        if (role == TenantRole.OWNER) {
            throw new UseOwnershipTransferException();
        }
        TenantMembership target = memberships.findByTenantIdAndUserId(tenantId, userId)
            .orElseThrow(TenantMemberNotFoundException::new);
        if (target.getRole() == TenantRole.OWNER) {
            throw new UseOwnershipTransferException();
        }
        target.changeRole(role);
        return target.toMemberDto();
    }

    @Transactional(readOnly = true)
    public List<User> requireMembers(UUID tenantId, Collection<UUID> userIds) {
        Set<UUID> wanted = new HashSet<>(userIds);
        List<User> found = memberships.findByTenantIdAndUserIdIn(tenantId, wanted).stream()
            .map(TenantMembership::getUser)
            .toList();
        if (found.size() != wanted.size()) {
            throw new UserNotInTenantException();
        }
        return found;
    }
}
