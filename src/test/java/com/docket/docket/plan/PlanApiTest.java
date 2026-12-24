package com.docket.docket.plan;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class PlanApiTest extends ApiTest {

    @Test
    void newUserStartsOnTheFreePlan() {
        TestUser user = newUser();

        get(user, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.plan").isEqualTo("FREE");
    }

    @Test
    void freePlanShowsItsMaximums() {
        TestUser user = newUser();

        get(user, "/me/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits[?(@.name == 'OWNED_WORKSPACES')].max").isEqualTo(1)
            .jsonPath("$.data.limits[?(@.name == 'GROUPS_PER_WORKSPACE')].max").isEqualTo(1)
            .jsonPath("$.data.limits[?(@.name == 'MEMBERS_PER_WORKSPACE')].max").isEqualTo(3);
    }

    @Test
    void countsOnlyWorkspacesThatTheUserOwns() {
        TestUser user = newUser();
        newWorkspace(user);
        TestUser otherOwner = newUser();
        addMember(otherOwner, newWorkspace(otherOwner), user);

        get(user, "/me/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits[?(@.name == 'OWNED_WORKSPACES')].used").isEqualTo(1);
    }

    @Test
    void showsTheMembersOfTheLargestWorkspace() {
        TestUser owner = newEnterpriseUser();
        String large = newWorkspace(owner);
        addMember(owner, large, newUser());
        addMember(owner, large, newUser());
        newWorkspace(owner);

        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits[?(@.name == 'MEMBERS_PER_WORKSPACE')].used").isEqualTo(3);
    }

    @Test
    void showsTheGroupsOfTheLargestWorkspace() {
        TestUser owner = newEnterpriseUser();
        String large = newWorkspace(owner);
        newGroup(owner, large);
        newGroup(owner, large);
        newGroup(owner, newWorkspace(owner));

        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits[?(@.name == 'GROUPS_PER_WORKSPACE')].used").isEqualTo(2);
    }
}
