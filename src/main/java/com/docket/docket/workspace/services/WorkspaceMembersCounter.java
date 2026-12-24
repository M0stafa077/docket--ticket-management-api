package com.docket.docket.workspace.services;

import java.util.OptionalLong;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.UsageCounter;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.workspace.repositories.WorkspaceMembershipRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkspaceMembersCounter implements UsageCounter {

    private final WorkspaceMembershipRepository memberships;

    @Override
    public PlanLimit limit() {
        return PlanLimit.MEMBERS_PER_WORKSPACE;
    }

    @Override
    public long highestUsage(UUID ownerId) {
        return memberships.countMembersOfLargestOwnedBy(ownerId);
    }

    @Override
    public OptionalLong usageIn(UUID workspaceId) {
        return OptionalLong.of(memberships.countByWorkspaceId(workspaceId));
    }
}
