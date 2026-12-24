package com.docket.docket.plan.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlanLimit {
    OWNED_WORKSPACES("owned workspaces"),
    GROUPS_PER_WORKSPACE("groups per workspace"),
    MEMBERS_PER_WORKSPACE("members per workspace");

    private final String label;
}
