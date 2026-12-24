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
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.plan.services.PlanLimits;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.events.AccessReducedEvent;
import com.docket.docket.workspace.services.WorkspaceAccess;
import com.docket.docket.workspace.services.WorkspaceLock;
import com.docket.docket.workspace.services.WorkspaceMemberService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupService {

    private static final Sort BY_NAME = Sort.by("name");
    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final GroupRepository groups;
    private final GroupMemberRepository groupMembers;
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final WorkspaceMemberService workspaceMembers;
    private final PlanLimits planLimits;
    private final ApplicationEventPublisher events;

    @Transactional
    public GroupDto create(UUID workspaceId, String name, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        WorkspaceMembership membership = access.require(workspaceId, user, WorkspacePermission.MANAGE_GROUPS);
        planLimits.require(
            access.ownerIdOf(workspaceId), PlanLimit.GROUPS_PER_WORKSPACE, groups.countByWorkspaceId(workspaceId) + 1);
        return saveUnique(Group.of(membership.getWorkspace(), name)).toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<GroupDto> list(UUID workspaceId, PageQuery page, User user) {
        access.membershipOf(workspaceId, user);
        return PageDto.of(groups.findByWorkspaceId(workspaceId, page.toPageable(BY_NAME)).map(Group::toDto));
    }

    @Transactional
    public GroupDto rename(UUID workspaceId, UUID groupId, String name, User user) {
        access.require(workspaceId, user, WorkspacePermission.MANAGE_GROUPS);
        Group group = findInWorkspace(workspaceId, groupId);
        group.rename(name);
        return saveUnique(group).toDto();
    }

    @Transactional
    public void delete(UUID workspaceId, UUID groupId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_GROUPS);
        groups.delete(lockInWorkspace(workspaceId, groupId));
        events.publishEvent(new AccessReducedEvent(workspaceId, user.getId()));
    }

    @Transactional(readOnly = true)
    public PageDto<UserSummaryDto> listMembers(UUID workspaceId, UUID groupId, PageQuery page, User user) {
        access.membershipOf(workspaceId, user);
        findInWorkspace(workspaceId, groupId);
        return PageDto.of(groupMembers.findByGroupId(groupId, page.toPageable(BY_CREATED_AT))
            .map(member -> member.getUser().toSummaryDto()));
    }

    @Transactional
    public AddedDto addMembers(UUID workspaceId, UUID groupId, List<UUID> userIds, User user) {
        workspaceLock.pessimisticRead(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_GROUPS);
        Group group = lockInWorkspace(workspaceId, groupId);
        List<User> users = workspaceMembers.requireMembers(workspaceId, userIds);
        Set<UUID> existing = groupMembers.findUserIdsIn(groupId, userIds);
        List<GroupMember> added = users.stream()
            .filter(member -> !existing.contains(member.getId()))
            .map(member -> GroupMember.of(group, member, user))
            .toList();
        groupMembers.saveAll(added);
        return new AddedDto(added.size());
    }

    @Transactional
    public void removeMember(UUID workspaceId, UUID groupId, UUID userId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_GROUPS);
        findInWorkspace(workspaceId, groupId);
        groupMembers.deleteByGroupIdAndUserId(groupId, userId);
        events.publishEvent(new AccessReducedEvent(workspaceId, user.getId()));
    }

    @Transactional(readOnly = true)
    public Group findInWorkspace(UUID workspaceId, UUID groupId) {
        return groups.findByIdAndWorkspaceId(groupId, workspaceId).orElseThrow(GroupNotFoundException::new);
    }

    private Group lockInWorkspace(UUID workspaceId, UUID groupId) {
        return groups.pessimisticWriteLockByIdAndWorkspaceId(groupId, workspaceId)
            .orElseThrow(GroupNotFoundException::new);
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
