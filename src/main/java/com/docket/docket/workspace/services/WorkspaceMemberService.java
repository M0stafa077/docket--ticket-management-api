package com.docket.docket.tenant.services;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.events.AccessReducedEvent;
import com.docket.docket.tenant.events.TenantMemberRemovedEvent;
import com.docket.docket.tenant.exceptions.CannotTransferToSelfException;
import com.docket.docket.tenant.exceptions.OwnerCannotLeaveException;
import com.docket.docket.tenant.exceptions.TenantMemberNotFoundException;
import com.docket.docket.tenant.exceptions.TenantNotFoundException;
import com.docket.docket.tenant.exceptions.UseOwnershipTransferException;
import com.docket.docket.tenant.exceptions.UserNotInTenantException;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.tenant.repositories.TenantRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantMemberService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final TenantRepository tenants;
    private final TenantMembershipRepository memberships;
    private final TenantAccess access;
    private final TenantLock tenantLock;
    private final UserRepository users;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageDto<TenantMemberDto> list(UUID tenantId, PageQuery page, User user) {
        access.membershipOf(tenantId, user);
        return PageDto.of(memberships.findByTenantId(tenantId, page.toPageable(BY_CREATED_AT))
            .map(TenantMembership::toMemberDto));
    }

    @Transactional(readOnly = true)
    public PageDto<TenantMemberDto> listForAdmin(UUID tenantId, PageQuery page) {
        if (!tenants.existsById(tenantId)) {
            throw new TenantNotFoundException();
        }
        return PageDto.of(memberships.findByTenantId(tenantId, page.toPageable(BY_CREATED_AT))
            .map(TenantMembership::toMemberDto));
    }

    @Transactional
    public TenantMemberDto changeRole(UUID tenantId, UUID userId, TenantRole role, User user) {
        tenantLock.pessimisticWrite(tenantId);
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
        events.publishEvent(new AccessReducedEvent(tenantId, user.getId()));
        return target.toMemberDto();
    }

    @Transactional
    public void remove(UUID tenantId, UUID userId, User actor) {
        if (userId.equals(actor.getId())) {
            leave(tenantId, actor);
            return;
        }
        tenantLock.pessimisticWrite(tenantId);
        TenantMembership actorMembership = access.require(tenantId, actor, TenantPermission.REMOVE_MEMBERS);
        TenantMembership target = memberships.findByTenantIdAndUserId(tenantId, userId)
            .orElseThrow(TenantMemberNotFoundException::new);
        if (target.getRole() != TenantRole.MEMBER) {
            actorMembership.require(TenantPermission.REMOVE_ADMINS);
        }
        removeMembership(target, actor);
    }

    @Transactional
    public void leave(UUID tenantId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        removeMembership(access.membershipOf(tenantId, user), user);
    }

    @Transactional
    public TenantDto transferOwnership(UUID tenantId, UUID targetUserId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        TenantMembership caller = access.require(tenantId, user, TenantPermission.TRANSFER_OWNERSHIP);
        if (targetUserId.equals(user.getId())) {
            throw new CannotTransferToSelfException();
        }
        TenantMembership target = memberships.findByTenantIdAndUserId(tenantId, targetUserId)
            .orElseThrow(TenantMemberNotFoundException::new);
        target.changeRole(TenantRole.OWNER);
        caller.changeRole(TenantRole.ADMIN);
        return caller.toTenantDto();
    }

    private void removeMembership(TenantMembership membership, User actor) {
        if (membership.getRole() == TenantRole.OWNER) {
            throw new OwnerCannotLeaveException();
        }
        UUID tenantId = membership.getTenant().getId();
        UUID userId = membership.getUser().getId();
        memberships.delete(membership);
        users.clearPinnedTenant(userId, tenantId);
        events.publishEvent(new TenantMemberRemovedEvent(tenantId, userId));
        events.publishEvent(new AccessReducedEvent(tenantId, actor.getId()));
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
