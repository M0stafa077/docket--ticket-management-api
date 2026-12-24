package com.docket.docket.workspace.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.UsageCounter;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.workspace.enums.WorkspaceRole;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OwnedWorkspacesCounter implements UsageCounter {

    private final WorkspaceMembershipRepository memberships;

    @Override
    public PlanLimit limit() {
        return PlanLimit.OWNED_WORKSPACES;
    }

    @Override
    public long highestUsage(UUID ownerId) {
        return memberships.countByUserIdAndRole(ownerId, WorkspaceRole.OWNER);
    }
}
