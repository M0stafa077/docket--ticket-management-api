package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.Parallel;
import com.docket.docket.support.TestUser;

class MemberLimitApiTest extends ApiTest {

    @Test
    void fourthMemberCannotJoinAFreeWorkspace() {
        TestUser owner = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, newUser());
        TestUser fourth = newUser();

        accept(fourth, invite(owner, workspace, fourth, "MEMBER"))
            .expectStatus().isEqualTo(422)
            .expectBody()
            .jsonPath("$.error.code").isEqualTo("plan_limit_reached")
            .jsonPath("$.error.message").isEqualTo("Plan limit reached: members per workspace (maximum 3)");

        get(owner, "/workspaces/" + workspace + "/members")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.totalItems").isEqualTo(3);
    }

    @Test
    void invitationWorksAfterAMemberLeaves() {
        TestUser owner = newUser();
        TestUser leaving = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, leaving);
        TestUser waiting = newUser();
        String invitation = invite(owner, workspace, waiting, "MEMBER");
        accept(waiting, invitation).expectStatus().isEqualTo(422);

        leave(leaving, workspace).expectStatus().isNoContent();

        accept(waiting, invitation).expectStatus().isOk();
    }

    @Test
    void fullWorkspaceCanStillInvite() {
        TestUser owner = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, newUser());

        send(HttpMethod.POST, owner, "/workspaces/" + workspace + "/invitations",
            Map.of("email", newUser().email(), "role", "MEMBER"))
            .expectStatus().isCreated();
    }

    @Test
    void anotherFullWorkspaceDoesNotBlockThisOne() {
        TestUser owner = newEnterpriseUser();
        String full = newWorkspace(owner);
        String other = newWorkspace(owner);
        for (int i = 0; i < 3; i++) {
            addMember(owner, full, newUser());
        }
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();
        TestUser joining = newUser();

        accept(joining, invite(owner, other, joining, "MEMBER")).expectStatus().isOk();
    }

    @Test
    void professionalWorkspaceStopsAtFifteenMembers() {
        TestUser owner = newUser();
        changePlan(newAdmin(), owner, "PROFESSIONAL").expectStatus().isOk();
        String workspace = newWorkspace(owner);
        for (int i = 0; i < 14; i++) {
            addMember(owner, workspace, newUser());
        }
        TestUser sixteenth = newUser();

        accept(sixteenth, invite(owner, workspace, sixteenth, "MEMBER")).expectStatus().isEqualTo(422);
    }

    @Test
    void enterpriseWorkspaceHasNoMemberLimit() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);

        for (int i = 0; i < 15; i++) {
            addMember(owner, workspace, newUser());
        }
    }

    @Test
    void parallelRequestsFillOneSeat() throws Exception {
        for (int round = 0; round < 20; round++) {
            TestUser owner = newUser();
            TestUser first = newUser();
            TestUser second = newUser();
            String workspace = newWorkspace(owner);
            addMember(owner, workspace, newUser());
            String firstInvitation = invite(owner, workspace, first, "MEMBER");
            String secondInvitation = invite(owner, workspace, second, "MEMBER");

            assertThat(Parallel.run(List.of(
                () -> status(accept(first, firstInvitation)),
                () -> status(accept(second, secondInvitation))
            ))).containsExactlyInAnyOrder(200, 422);
        }
    }
}
