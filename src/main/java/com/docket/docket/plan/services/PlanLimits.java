package com.docket.docket.plan.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.enums.Plan;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.plan.exceptions.PlanLimitReachedException;
import com.docket.docket.user.exceptions.UserNotFoundException;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PlanLimits {

    private final UserRepository users;
    private final PlanUsage usage;

    public void require(UUID ownerId, PlanLimit limit, long countAfter) {
        users.pessimisticReadLockById(ownerId).orElseThrow(UserNotFoundException::new);
        Integer max = planOf(ownerId).max(limit);
        if (max != null && countAfter > max) {
            throw new PlanLimitReachedException(limit, max);
        }
    }

    public boolean isOverAnyLimit(UUID ownerId) {
        return PlanUsage.isOverAny(usage.ofOwner(ownerId, planOf(ownerId)));
    }

    private Plan planOf(UUID ownerId) {
        return users.findPlanById(ownerId).orElseThrow(UserNotFoundException::new);
    }
}
