package com.docket.docket.workspace.services;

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
import com.docket.docket.plan.services.PlanLimits;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceMemberDto;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.enums.WorkspaceRole;
import com.docket.docket.workspace.events.AccessReducedEvent;
import com.docket.docket.workspace.events.WorkspaceMemberRemovedEvent;
import com.docket.docket.workspace.exceptions.CannotTransferToSelfException;
import com.docket.docket.workspace.exceptions.NewOwnerPlanLimitException;
import com.docket.docket.workspace.exceptions.OwnerCannotLeaveException;
import com.docket.docket.workspace.exceptions.WorkspaceMemberNotFoundException;
import com.docket.docket.workspace.exceptions.WorkspaceNotFoundException;
import com.docket.docket.workspace.exceptions.UseOwnershipTransferException;
import com.docket.docket.workspace.exceptions.UserNotInWorkspaceException;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;
import com.docket.docket.workspace.repositories.WorkspaceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkspaceMemberService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final WorkspaceRepository workspaces;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final UserRepository users;
    private final PlanLimits planLimits;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageDto<WorkspaceMemberDto> list(UUID workspaceId, PageQuery page, User user) {
        access.membershipOf(workspaceId, user);
        return PageDto.of(memberships.findByWorkspaceId(workspaceId, page.toPageable(BY_CREATED_AT))
            .map(WorkspaceMembership::toMemberDto));
    }

    @Transactional(readOnly = true)
    public PageDto<WorkspaceMemberDto> listForAdmin(UUID workspaceId, PageQuery page) {
        if (!workspaces.existsById(workspaceId)) {
            throw new WorkspaceNotFoundException();
        }
        return PageDto.of(memberships.findByWorkspaceId(workspaceId, page.toPageable(BY_CREATED_AT))
            .map(WorkspaceMembership::toMemberDto));
    }

    @Transactional
    public WorkspaceMemberDto changeRole(UUID workspaceId, UUID userId, WorkspaceRole role, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.CHANGE_MEMBER_ROLE);
        if (role == WorkspaceRole.OWNER) {
            throw new UseOwnershipTransferException();
        }
        WorkspaceMembership target = memberships.findByWorkspaceIdAndUserId(workspaceId, userId)
            .orElseThrow(WorkspaceMemberNotFoundException::new);
        if (target.getRole() == WorkspaceRole.OWNER) {
            throw new UseOwnershipTransferException();
        }
        target.changeRole(role);
        events.publishEvent(new AccessReducedEvent(workspaceId, user.getId()));
        return target.toMemberDto();
    }

    @Transactional
    public void remove(UUID workspaceId, UUID userId, User actor) {
        if (userId.equals(actor.getId())) {
            leave(workspaceId, actor);
            return;
        }
        workspaceLock.pessimisticWrite(workspaceId);
        WorkspaceMembership actorMembership = access.require(workspaceId, actor, WorkspacePermission.REMOVE_MEMBERS);
        WorkspaceMembership target = memberships.findByWorkspaceIdAndUserId(workspaceId, userId)
            .orElseThrow(WorkspaceMemberNotFoundException::new);
        if (target.getRole() != WorkspaceRole.MEMBER) {
            actorMembership.require(WorkspacePermission.REMOVE_ADMINS);
        }
        removeMembership(target, actor);
    }

    @Transactional
    public void leave(UUID workspaceId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        removeMembership(access.membershipOf(workspaceId, user), user);
    }

    @Transactional
    public WorkspaceDto transferOwnership(UUID workspaceId, UUID targetUserId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        WorkspaceMembership caller = access.require(workspaceId, user, WorkspacePermission.TRANSFER_OWNERSHIP);
        if (targetUserId.equals(user.getId())) {
            throw new CannotTransferToSelfException();
        }
        WorkspaceMembership target = memberships.findByWorkspaceIdAndUserId(workspaceId, targetUserId)
            .orElseThrow(WorkspaceMemberNotFoundException::new);
        users.pessimisticWriteLockById(targetUserId).orElseThrow(WorkspaceMemberNotFoundException::new);
        target.changeRole(WorkspaceRole.OWNER);
        caller.changeRole(WorkspaceRole.ADMIN);
        if (planLimits.isOverAnyLimit(targetUserId)) {
            throw new NewOwnerPlanLimitException();
        }
        return caller.toWorkspaceDto();
    }

    private void removeMembership(WorkspaceMembership membership, User actor) {
        if (membership.getRole() == WorkspaceRole.OWNER) {
            throw new OwnerCannotLeaveException();
        }
        UUID workspaceId = membership.getWorkspace().getId();
        UUID userId = membership.getUser().getId();
        memberships.delete(membership);
        users.clearPinnedWorkspace(userId, workspaceId);
        events.publishEvent(new WorkspaceMemberRemovedEvent(workspaceId, userId));
        events.publishEvent(new AccessReducedEvent(workspaceId, actor.getId()));
    }

    @Transactional(readOnly = true)
    public List<User> requireMembers(UUID workspaceId, Collection<UUID> userIds) {
        Set<UUID> wanted = new HashSet<>(userIds);
        List<User> found = memberships.findByWorkspaceIdAndUserIdIn(workspaceId, wanted).stream()
            .map(WorkspaceMembership::getUser)
            .toList();
        if (found.size() != wanted.size()) {
            throw new UserNotInWorkspaceException();
        }
        return found;
    }
}
