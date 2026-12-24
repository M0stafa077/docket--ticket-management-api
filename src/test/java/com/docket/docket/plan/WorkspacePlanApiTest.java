package com.docket.docket.plan;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class WorkspacePlanApiTest extends ApiTest {

    @Test
    void memberSeesTheUsageOfThisWorkspace() {
        TestUser owner = newEnterpriseUser();
        TestUser member = newUser();
        String small = newWorkspace(owner);
        addMember(owner, small, member);
        newGroup(owner, small);
        String large = newWorkspace(owner);
        addMember(owner, large, newUser());
        addMember(owner, large, newUser());
        newGroup(owner, large);
        newGroup(owner, large);

        get(member, "/workspaces/" + small + "/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.plan").isEqualTo("ENTERPRISE")
            .jsonPath("$.data.limits[?(@.name == 'MEMBERS_PER_WORKSPACE')].used").isEqualTo(2)
            .jsonPath("$.data.limits[?(@.name == 'GROUPS_PER_WORKSPACE')].used").isEqualTo(1);
    }

    @Test
    void showsOnlyTheLimitsPerWorkspace() {
        TestUser owner = newUser();
        String workspace = newWorkspace(owner);

        get(owner, "/workspaces/" + workspace + "/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits.length()").isEqualTo(2)
            .jsonPath("$.data.limits[?(@.name == 'OWNED_WORKSPACES')]").isEmpty();
    }

    @Test
    void strangerGetsNotFound() {
        String workspace = newWorkspace(newUser());

        get(newUser(), "/workspaces/" + workspace + "/plan")
            .expectStatus().isNotFound()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_not_found");
    }

    @Test
    void workspaceThatFitsIsReadOnlyWhenItsOwnerIsOverElsewhere() {
        TestUser owner = newEnterpriseUser();
        String first = newWorkspace(owner);
        String second = newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        clock.advance(Duration.ofDays(14));

        for (String workspace : List.of(first, second)) {
            get(owner, "/workspaces/" + workspace + "/plan")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.readOnly").isEqualTo(true)
                .jsonPath("$.data.graceEndsAt").isEqualTo("2027-01-15T10:00:00Z");
        }
    }
}
