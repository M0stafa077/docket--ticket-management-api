package com.docket.docket.plan.enums;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Plan {
    FREE(1, 1, 3),
    PROFESSIONAL(5, 5, 15),
    ENTERPRISE(null, null, null);

    private final Integer ownedWorkspaces;
    private final Integer groupsPerWorkspace;
    private final Integer membersPerWorkspace;

    public Integer max(PlanLimit limit) {
        return switch (limit) {
            case OWNED_WORKSPACES -> ownedWorkspaces;
            case GROUPS_PER_WORKSPACE -> groupsPerWorkspace;
            case MEMBERS_PER_WORKSPACE -> membersPerWorkspace;
        };
    }
}
