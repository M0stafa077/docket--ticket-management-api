package com.docket.docket.workspace.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.exceptions.WorkspaceNotFoundException;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkspaceAccess {

    private final WorkspaceMembershipRepository memberships;

    public WorkspaceMembership membershipOf(UUID workspaceId, User user) {
        return memberships.findByWorkspaceIdAndUserId(workspaceId, user.getId())
            .orElseThrow(WorkspaceNotFoundException::new);
    }

    public WorkspaceMembership require(UUID workspaceId, User user, WorkspacePermission permission) {
        return membershipOf(workspaceId, user).require(permission);
    }

    public UUID ownerIdOf(UUID workspaceId) {
        return memberships.findOwnerId(workspaceId).orElseThrow(WorkspaceNotFoundException::new);
    }
}
