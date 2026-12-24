package com.docket.docket.workspace.services;

import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.plan.services.PlanLimits;
import com.docket.docket.plan.services.PlanService;
import com.docket.docket.plan.services.ReadOnlyRule;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;
import com.docket.docket.user.exceptions.UserNotFoundException;
import com.docket.docket.workspace.dtos.AdminWorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.entities.Workspace;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.enums.WorkspaceRole;
import com.docket.docket.workspace.exceptions.WorkspaceNotFoundException;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;
import com.docket.docket.workspace.repositories.WorkspaceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final WorkspaceRepository workspaces;
    private final WorkspaceMembershipRepository memberships;
    private final UserRepository users;
    private final WorkspaceAccess access;
    private final PlanService planService;
    private final PlanLimits planLimits;
    private final ReadOnlyRule readOnlyRule;

    @Transactional
    public WorkspaceDto create(String name, User user) {
        users.pessimisticWriteLockById(user.getId()).orElseThrow(UserNotFoundException::new);
        readOnlyRule.requireWritable(user.getId());
        long owned = memberships.countByUserIdAndRole(user.getId(), WorkspaceRole.OWNER);
        planLimits.require(user.getId(), PlanLimit.OWNED_WORKSPACES, owned + 1);
        Workspace workspace = workspaces.save(Workspace.of(name, user));
        return memberships.save(WorkspaceMembership.of(workspace, user, WorkspaceRole.OWNER)).toWorkspaceDto();
    }

    @Transactional(readOnly = true)
    public PageDto<WorkspaceDto> list(User user, PageQuery page) {
        return workspacesOf(user.getId(), page);
    }

    @Transactional(readOnly = true)
    public PageDto<WorkspaceDto> listForUser(UUID userId, PageQuery page) {
        if (!users.existsById(userId)) {
            throw new UserNotFoundException();
        }
        return workspacesOf(userId, page);
    }

    @Transactional(readOnly = true)
    public PageDto<AdminWorkspaceDto> listAll(PageQuery page) {
        return PageDto.of(workspaces.findAll(page.toPageable(BY_CREATED_AT)).map(Workspace::toAdminDto));
    }

    @Transactional(readOnly = true)
    public void requireExists(UUID workspaceId) {
        if (!workspaces.existsById(workspaceId)) {
            throw new WorkspaceNotFoundException();
        }
    }

    @Transactional(readOnly = true)
    public PlanDto planOf(UUID workspaceId, User user) {
        access.membershipOf(workspaceId, user);
        return planService.ofWorkspace(workspaceId, access.ownerIdOf(workspaceId));
    }

    private PageDto<WorkspaceDto> workspacesOf(UUID userId, PageQuery page) {
        return PageDto.of(memberships.findByUserId(userId, page.toPageable(BY_CREATED_AT))
            .map(WorkspaceMembership::toWorkspaceDto));
    }

    @Transactional
    public WorkspaceDto rename(UUID workspaceId, String name, User user) {
        WorkspaceMembership membership = access.require(workspaceId, user, WorkspacePermission.RENAME_WORKSPACE);
        membership.getWorkspace().rename(name);
        return membership.toWorkspaceDto();
    }

    @Transactional
    public void delete(UUID workspaceId, User user) {
        WorkspaceMembership membership = access.require(workspaceId, user, WorkspacePermission.DELETE_WORKSPACE);
        workspaces.delete(membership.getWorkspace());
    }
}
