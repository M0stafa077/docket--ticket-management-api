package com.docket.docket.group.services;

import java.util.OptionalLong;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.group.repositories.GroupRepository;
import com.docket.docket.plan.UsageCounter;
import com.docket.docket.plan.enums.PlanLimit;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkspaceGroupsCounter implements UsageCounter {

    private final GroupRepository groups;

    @Override
    public PlanLimit limit() {
        return PlanLimit.GROUPS_PER_WORKSPACE;
    }

    @Override
    public long highestUsage(UUID ownerId) {
        return groups.countGroupsOfLargestOwnedBy(ownerId);
    }

    @Override
    public OptionalLong usageIn(UUID workspaceId) {
        return OptionalLong.of(groups.countByWorkspaceId(workspaceId));
    }
}
