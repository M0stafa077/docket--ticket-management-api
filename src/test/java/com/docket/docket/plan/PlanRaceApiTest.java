package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.Parallel;
import com.docket.docket.support.TestUser;

class PlanRaceApiTest extends ApiTest {

    @Test
    void downgradeNeverMissesANewMember() throws Exception {
        TestUser admin = newAdmin();
        for (int round = 0; round < 20; round++) {
            TestUser owner = newUser();
            TestUser joining = newUser();
            changePlan(admin, owner, "PROFESSIONAL").expectStatus().isOk();
            String workspace = newWorkspace(owner);
            addMember(owner, workspace, newUser());
            addMember(owner, workspace, newUser());
            String invitation = invite(owner, workspace, joining, "MEMBER");

            List<Integer> statuses = Parallel.run(List.of(
                () -> status(accept(joining, invitation)),
                () -> status(changePlan(admin, owner, "FREE"))
            ));

            assertThat(statuses.get(0)).isIn(200, 422);
            assertThat(statuses.get(1)).isEqualTo(200);
            RestTestClient.BodyContentSpec plan = get(owner, "/me/plan").expectStatus().isOk().expectBody();
            if (statuses.get(0) == 200) {
                plan.jsonPath("$.data.graceEndsAt").isNotEmpty();
            } else {
                plan.jsonPath("$.data.graceEndsAt").isEmpty();
            }
        }
    }

    @Test
    void mixedRequestsNeverFail() throws Exception {
        TestUser admin = newAdmin();
        for (int round = 0; round < 20; round++) {
            TestUser owner = newUser();
            TestUser newOwner = newUser();
            TestUser leaving = newUser();
            TestUser firstJoining = newUser();
            TestUser secondJoining = newUser();
            changePlan(admin, owner, "PROFESSIONAL").expectStatus().isOk();
            String workspace = newWorkspace(owner);
            addMember(owner, workspace, newOwner);
            addMember(owner, workspace, leaving);
            String firstInvitation = invite(owner, workspace, firstJoining, "MEMBER");
            String secondInvitation = invite(owner, workspace, secondJoining, "MEMBER");

            assertThat(Parallel.run(List.of(
                () -> status(accept(firstJoining, firstInvitation)),
                () -> status(accept(secondJoining, secondInvitation)),
                () -> status(createGroup(owner, workspace)),
                () -> status(createGroup(owner, workspace)),
                () -> status(changePlan(admin, owner, "FREE")),
                () -> status(changePlan(admin, newOwner, "PROFESSIONAL")),
                () -> status(transfer(owner, workspace, newOwner)),
                () -> status(leave(leaving, workspace))
            ))).allMatch(status -> status < 500);
        }
    }
}
