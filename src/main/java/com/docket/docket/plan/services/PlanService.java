package com.docket.docket.plan.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.plan.UsageCounter;
import com.docket.docket.plan.dtos.LimitDto;
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.plan.enums.Plan;
import com.docket.docket.plan.enums.PlanLimit;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.exceptions.UserNotFoundException;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanService {

    private static final Duration GRACE_PERIOD = Duration.ofDays(14);

    private final UserRepository users;
    private final List<UsageCounter> counters;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PlanDto ofUser(UUID userId) {
        return toDto(users.findById(userId).orElseThrow(UserNotFoundException::new));
    }

    @Transactional(readOnly = true)
    public PlanDto ofWorkspace(UUID workspaceId, UUID ownerId) {
        PlanDto owner = ofUser(ownerId);
        List<LimitDto> limits = counters.stream()
            .sorted(Comparator.comparing(UsageCounter::limit))
            .flatMap(counter -> counter.usageIn(workspaceId).stream()
                .mapToObj(used -> new LimitDto(counter.limit(), owner.plan().max(counter.limit()), used)))
            .toList();
        return new PlanDto(owner.plan(), limits, owner.graceEndsAt(), owner.readOnly());
    }

    @Transactional
    public PlanDto change(UUID userId, Plan plan) {
        User user = users.pessimisticWriteLockById(userId).orElseThrow(UserNotFoundException::new);
        if (user.getPlan() != plan) {
            user.changePlan(plan, isOverAny(limitsOf(userId, plan)) ? clock.instant().plus(GRACE_PERIOD) : null);
        }
        return toDto(user);
    }

    private PlanDto toDto(User user) {
        List<LimitDto> limits = limitsOf(user.getId(), user.getPlan());
        Instant graceEndsAt = isOverAny(limits) ? user.getGraceEndsAt() : null;
        boolean readOnly = graceEndsAt != null && !clock.instant().isBefore(graceEndsAt);
        return new PlanDto(user.getPlan(), limits, graceEndsAt, readOnly);
    }

    private static boolean isOverAny(List<LimitDto> limits) {
        return limits.stream().anyMatch(limit -> limit.max() != null && limit.used() > limit.max());
    }

    private List<LimitDto> limitsOf(UUID ownerId, Plan plan) {
        return Arrays.stream(PlanLimit.values())
            .map(limit -> new LimitDto(limit, plan.max(limit), highestUsage(limit, ownerId)))
            .toList();
    }

    private long highestUsage(PlanLimit limit, UUID ownerId) {
        return counters.stream()
            .filter(counter -> counter.limit() == limit)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No usage counter for " + limit))
            .highestUsage(ownerId);
    }
}
