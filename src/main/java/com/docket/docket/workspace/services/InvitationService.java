package com.docket.docket.workspace.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.plan.services.PlanLimits;
import com.docket.docket.plan.services.ReadOnlyRule;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.InvitationDto;
import com.docket.docket.workspace.dtos.InviteRequest;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.entities.WorkspaceInvitation;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.InvitationStatus;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.enums.WorkspaceRole;
import com.docket.docket.workspace.exceptions.AlreadyWorkspaceMemberException;
import com.docket.docket.workspace.exceptions.InvalidInvitationRoleException;
import com.docket.docket.workspace.exceptions.InvitationAlreadyPendingException;
import com.docket.docket.workspace.exceptions.InvitationNotFoundException;
import com.docket.docket.workspace.repositories.WorkspaceInvitationRepository;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvitationService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final WorkspaceInvitationRepository invitations;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final PlanLimits planLimits;
    private final ReadOnlyRule readOnlyRule;

    @Transactional
    public InvitationDto invite(UUID workspaceId, InviteRequest request, User user) {
        WorkspaceMembership membership = access.require(workspaceId, user, WorkspacePermission.INVITE_MEMBERS);
        if (request.role() == WorkspaceRole.OWNER) {
            throw new InvalidInvitationRoleException();
        }
        if (request.role() == WorkspaceRole.ADMIN) {
            membership.require(WorkspacePermission.INVITE_ADMINS);
        }
        String email = User.normalizeEmail(request.email());
        Instant now = Instant.now();
        if (memberships.existsByWorkspaceIdAndUserEmail(workspaceId, email)) {
            throw new AlreadyWorkspaceMemberException();
        }
        if (invitations.existsByWorkspaceIdAndEmailAndStatusAndExpiresAtAfter(
                workspaceId, email, InvitationStatus.PENDING, now)) {
            throw new InvitationAlreadyPendingException();
        }
        return invitations
            .save(WorkspaceInvitation.of(membership.getWorkspace(), email, request.role(), user, now))
            .toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<InvitationDto> listForWorkspace(UUID workspaceId, PageQuery page, User user) {
        access.require(workspaceId, user, WorkspacePermission.INVITE_MEMBERS);
        return PageDto.of(
            invitations.findByWorkspaceIdAndStatusAndExpiresAtAfter(
                workspaceId, InvitationStatus.PENDING,
                Instant.now(),
                page.toPageable(BY_CREATED_AT)
            )
            .map(WorkspaceInvitation::toDto));
    }

    @Transactional
    public void revoke(UUID workspaceId, UUID invitationId, User user) {
        access.require(workspaceId, user, WorkspacePermission.INVITE_MEMBERS);
        WorkspaceInvitation invitation = invitations.findByIdAndWorkspaceId(invitationId, workspaceId)
            .filter(found -> found.isOpen(Instant.now()))
            .orElseThrow(InvitationNotFoundException::new);
        invitation.revoke();
    }

    @Transactional(readOnly = true)
    public PageDto<InvitationDto> listMine(User user, PageQuery page) {
        return PageDto.of(
            invitations.findByEmailAndStatusAndExpiresAtAfter(
                user.getEmail(),
                InvitationStatus.PENDING,
                Instant.now(),
                page.toPageable(BY_CREATED_AT)
            )
            .map(WorkspaceInvitation::toDto));
    }

    @Transactional
    public WorkspaceDto accept(UUID invitationId, User user) {
        UUID workspaceId = invitations.findWorkspaceId(invitationId, user.getEmail())
            .orElseThrow(InvitationNotFoundException::new);
        workspaceLock.pessimisticWrite(workspaceId);
        WorkspaceInvitation invitation = openInvitationOf(invitationId, user);
        UUID ownerId = access.ownerIdOf(workspaceId);
        readOnlyRule.requireWritable(ownerId);
        planLimits.require(
            ownerId,
            PlanLimit.MEMBERS_PER_WORKSPACE,
            memberships.countByWorkspaceId(workspaceId) + 1
        );
        invitation.accept();
        return memberships.save(WorkspaceMembership.of(invitation.getWorkspace(), user, invitation.getRole()))
            .toWorkspaceDto();
    }

    @Transactional
    public void decline(UUID invitationId, User user) {
        openInvitationOf(invitationId, user).decline();
    }

    private WorkspaceInvitation openInvitationOf(UUID invitationId, User user) {
        return invitations.pessimisticWriteLockById(invitationId)
            .filter(found -> found.getEmail().equals(user.getEmail()) && found.isOpen(Instant.now()))
            .orElseThrow(InvitationNotFoundException::new);
    }
}
