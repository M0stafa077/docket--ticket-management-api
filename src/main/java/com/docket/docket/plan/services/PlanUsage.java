package com.docket.docket.plan.services;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.UsageCounter;
import com.docket.docket.plan.dtos.LimitDto;
import com.docket.docket.plan.enums.Plan;
import com.docket.docket.plan.enums.PlanLimit;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class PlanUsage {

    private final List<UsageCounter> counters;

    List<LimitDto> ofOwner(UUID ownerId, Plan plan) {
        return Arrays.stream(PlanLimit.values())
            .map(limit -> new LimitDto(limit, plan.max(limit), highestUsage(limit, ownerId)))
            .toList();
    }

    List<LimitDto> ofWorkspace(UUID workspaceId, Plan plan) {
        return counters.stream()
            .sorted(Comparator.comparing(UsageCounter::limit))
            .flatMap(counter -> counter.usageIn(workspaceId).stream()
                .mapToObj(used -> new LimitDto(counter.limit(), plan.max(counter.limit()), used)))
            .toList();
    }

    static boolean isOverAny(List<LimitDto> limits) {
        return limits.stream().anyMatch(limit -> limit.max() != null && limit.used() > limit.max());
    }

    private long highestUsage(PlanLimit limit, UUID ownerId) {
        return counters.stream()
            .filter(counter -> counter.limit() == limit)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No usage counter for " + limit))
            .highestUsage(ownerId);
    }
}
