package com.docket.docket.plan.services;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.plan.exceptions.WorkspaceReadOnlyException;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReadOnlyRule {

    private final UserRepository users;
    private final PlanLimits limits;
    private final Clock clock;

    public boolean isReadOnly(UUID ownerId) {
        boolean graceIsOver = users.findGraceEndsAtById(ownerId).filter(this::hasPassed).isPresent();
        return graceIsOver && limits.isOverAnyLimit(ownerId);
    }

    public void requireWritable(UUID ownerId) {
        if (isReadOnly(ownerId)) {
            throw new WorkspaceReadOnlyException();
        }
    }

    boolean hasPassed(Instant graceEndsAt) {
        return !clock.instant().isBefore(graceEndsAt);
    }
}
