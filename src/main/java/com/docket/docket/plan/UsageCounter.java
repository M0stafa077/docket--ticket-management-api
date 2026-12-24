package com.docket.docket.plan;

import java.util.OptionalLong;
import java.util.UUID;

import com.docket.docket.plan.enums.PlanLimit;

public interface UsageCounter {

    PlanLimit limit();

    long highestUsage(UUID ownerId);

    default OptionalLong usageIn(UUID workspaceId) {
        return OptionalLong.empty();
    }
}
