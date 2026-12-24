package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.Parallel;
import com.docket.docket.support.TestUser;

class GroupLimitApiTest extends ApiTest {

    @Test
    void freeWorkspaceCannotHaveASecondGroup() {
        TestUser owner = newUser();
        String workspace = newWorkspace(owner);
        newGroup(owner, workspace);

        createGroup(owner, workspace)
            .expectStatus().isEqualTo(422)
            .expectBody()
            .jsonPath("$.error.code").isEqualTo("plan_limit_reached")
            .jsonPath("$.error.message").isEqualTo("Plan limit reached: groups per workspace (maximum 1)");
    }

    @Test
    void adminIsLimitedByThePlanOfTheOwner() {
        TestUser owner = newUser();
        TestUser admin = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newGroup(owner, workspace);
        accept(admin, invite(owner, workspace, admin, "ADMIN")).expectStatus().isOk();

        createGroup(admin, workspace).expectStatus().isEqualTo(422);
    }

    @Test
    void anotherFullWorkspaceDoesNotBlockThisOne() {
        TestUser owner = newEnterpriseUser();
        String full = newWorkspace(owner);
        String empty = newWorkspace(owner);
        newGroup(owner, full);
        newGroup(owner, full);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        createGroup(owner, empty).expectStatus().isCreated();
    }

    @Test
    void upgradeAllowsMoreGroupsAtOnce() {
        TestUser owner = newUser();
        String workspace = newWorkspace(owner);
        newGroup(owner, workspace);
        createGroup(owner, workspace).expectStatus().isEqualTo(422);

        changePlan(newAdmin(), owner, "PROFESSIONAL").expectStatus().isOk();

        createGroup(owner, workspace).expectStatus().isCreated();
    }

    @Test
    void professionalWorkspaceStopsAtFiveGroups() {
        TestUser owner = newUser();
        changePlan(newAdmin(), owner, "PROFESSIONAL").expectStatus().isOk();
        String workspace = newWorkspace(owner);
        for (int i = 0; i < 5; i++) {
            newGroup(owner, workspace);
        }

        createGroup(owner, workspace).expectStatus().isEqualTo(422);
    }

    @Test
    void parallelRequestsCreateOneGroup() throws Exception {
        for (int round = 0; round < 20; round++) {
            TestUser owner = newUser();
            String workspace = newWorkspace(owner);
            Callable<Integer> create = () -> status(createGroup(owner, workspace));

            assertThat(Parallel.run(List.of(create, create))).containsExactlyInAnyOrder(201, 422);
        }
    }
}
