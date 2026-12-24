package com.docket.docket.workspace.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.WorkspaceOwners;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkspaceOwnerLookup implements WorkspaceOwners {

    private final WorkspaceMembershipRepository memberships;

    @Override
    public Optional<UUID> ownerOf(UUID workspaceId) {
        return memberships.findOwnerId(workspaceId);
    }

    @Override
    public boolean isMember(UUID workspaceId, UUID userId) {
        return memberships.existsByWorkspaceIdAndUserId(workspaceId, userId);
    }
}
