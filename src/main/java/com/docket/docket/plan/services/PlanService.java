package com.docket.docket.plan.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.plan.dtos.LimitDto;
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.plan.enums.Plan;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.exceptions.UserNotFoundException;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanService {

    private static final Duration GRACE_PERIOD = Duration.ofDays(14);

    private final UserRepository users;
    private final PlanUsage usage;
    private final ReadOnlyRule readOnlyRule;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PlanDto ofUser(UUID userId) {
        return toDto(users.findById(userId).orElseThrow(UserNotFoundException::new));
    }

    @Transactional(readOnly = true)
    public PlanDto ofWorkspace(UUID workspaceId, UUID ownerId) {
        PlanDto owner = ofUser(ownerId);
        return new PlanDto(
            owner.plan(), usage.ofWorkspace(workspaceId, owner.plan()), owner.graceEndsAt(), owner.readOnly());
    }

    @Transactional
    public PlanDto change(UUID userId, Plan plan) {
        User user = users.pessimisticWriteLockById(userId).orElseThrow(UserNotFoundException::new);
        if (user.getPlan() != plan) {
            boolean overAny = PlanUsage.isOverAny(usage.ofOwner(userId, plan));
            user.changePlan(plan, overAny ? clock.instant().plus(GRACE_PERIOD) : null);
        }
        return toDto(user);
    }

    private PlanDto toDto(User user) {
        List<LimitDto> limits = usage.ofOwner(user.getId(), user.getPlan());
        Instant graceEndsAt = PlanUsage.isOverAny(limits) ? user.getGraceEndsAt() : null;
        boolean readOnly = graceEndsAt != null && readOnlyRule.hasPassed(graceEndsAt);
        return new PlanDto(user.getPlan(), limits, graceEndsAt, readOnly);
    }
}
