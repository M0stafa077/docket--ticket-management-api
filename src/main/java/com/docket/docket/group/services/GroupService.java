package com.docket.docket.group.services;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.AddedDto;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.group.dtos.GroupDto;
import com.docket.docket.group.entities.Group;
import com.docket.docket.group.entities.GroupMember;
import com.docket.docket.group.exceptions.GroupNameTakenException;
import com.docket.docket.group.exceptions.GroupNotFoundException;
import com.docket.docket.group.repositories.GroupMemberRepository;
import com.docket.docket.group.repositories.GroupRepository;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.events.AccessReducedEvent;
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.tenant.services.TenantLock;
import com.docket.docket.tenant.services.TenantMemberService;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupService {

    private static final Sort BY_NAME = Sort.by("name");
    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final GroupRepository groups;
    private final GroupMemberRepository groupMembers;
    private final TenantAccess access;
    private final TenantLock tenantLock;
    private final TenantMemberService tenantMembers;
    private final ApplicationEventPublisher events;

    @Transactional
    public GroupDto create(UUID tenantId, String name, User user) {
        TenantMembership membership = access.require(tenantId, user, TenantPermission.MANAGE_GROUPS);
        return saveUnique(Group.of(membership.getTenant(), name)).toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<GroupDto> list(UUID tenantId, PageQuery page, User user) {
        access.membershipOf(tenantId, user);
        return PageDto.of(groups.findByTenantId(tenantId, page.toPageable(BY_NAME)).map(Group::toDto));
    }

    @Transactional
    public GroupDto rename(UUID tenantId, UUID groupId, String name, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_GROUPS);
        Group group = findInTenant(tenantId, groupId);
        group.rename(name);
        return saveUnique(group).toDto();
    }

    @Transactional
    public void delete(UUID tenantId, UUID groupId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_GROUPS);
        groups.delete(lockInTenant(tenantId, groupId));
        events.publishEvent(new AccessReducedEvent(tenantId, user.getId()));
    }

    @Transactional(readOnly = true)
    public PageDto<UserSummaryDto> listMembers(UUID tenantId, UUID groupId, PageQuery page, User user) {
        access.membershipOf(tenantId, user);
        findInTenant(tenantId, groupId);
        return PageDto.of(groupMembers.findByGroupId(groupId, page.toPageable(BY_CREATED_AT))
            .map(member -> member.getUser().toSummaryDto()));
    }

    @Transactional
    public AddedDto addMembers(UUID tenantId, UUID groupId, List<UUID> userIds, User user) {
        tenantLock.pessimisticRead(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_GROUPS);
        Group group = lockInTenant(tenantId, groupId);
        List<User> users = tenantMembers.requireMembers(tenantId, userIds);
        Set<UUID> existing = groupMembers.findUserIdsIn(groupId, userIds);
        List<GroupMember> added = users.stream()
            .filter(member -> !existing.contains(member.getId()))
            .map(member -> GroupMember.of(group, member, user))
            .toList();
        groupMembers.saveAll(added);
        return new AddedDto(added.size());
    }

    @Transactional
    public void removeMember(UUID tenantId, UUID groupId, UUID userId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_GROUPS);
        findInTenant(tenantId, groupId);
        groupMembers.deleteByGroupIdAndUserId(groupId, userId);
        events.publishEvent(new AccessReducedEvent(tenantId, user.getId()));
    }

    @Transactional(readOnly = true)
    public Group findInTenant(UUID tenantId, UUID groupId) {
        return groups.findByIdAndTenantId(groupId, tenantId).orElseThrow(GroupNotFoundException::new);
    }

    private Group lockInTenant(UUID tenantId, UUID groupId) {
        return groups.pessimisticWriteLockByIdAndTenantId(groupId, tenantId).orElseThrow(GroupNotFoundException::new);
    }

    private Group saveUnique(Group group) {
        try {
            return groups.saveAndFlush(group);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintKind.UNIQUE) {
                throw new GroupNameTakenException();
            }
            throw e;
        }
    }
}
