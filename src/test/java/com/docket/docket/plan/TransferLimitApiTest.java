package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.Parallel;
import com.docket.docket.support.TestUser;

class TransferLimitApiTest extends ApiTest {

    @Test
    void transferIsRefusedWhenTheNewOwnerHasNoRoom() {
        TestUser owner = newUser();
        TestUser newOwner = newUser();
        String workspace = newWorkspace(owner);
        newWorkspace(newOwner);
        addMember(owner, workspace, newOwner);

        transfer(owner, workspace, newOwner)
            .expectStatus().isEqualTo(422)
            .expectBody()
            .jsonPath("$.error.code").isEqualTo("new_owner_plan_limit")
            .jsonPath("$.error.message").isEqualTo("The workspace does not fit the plan of the new owner");

        get(owner, "/workspaces/" + workspace + "/members")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.items[?(@.role == 'OWNER')].userId").isEqualTo(owner.id().toString());
    }

    @Test
    void transferIsRefusedWhenTheWorkspaceIsTooLarge() {
        TestUser owner = newEnterpriseUser();
        TestUser newOwner = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newOwner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, newUser());

        transfer(owner, workspace, newOwner).expectStatus().isEqualTo(422);
    }

    @Test
    void transferThatFitsWorks() {
        TestUser owner = newUser();
        TestUser newOwner = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newOwner);

        transfer(owner, workspace, newOwner).expectStatus().isOk();

        get(newOwner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.limits[?(@.name == 'OWNED_WORKSPACES')].used").isEqualTo(1);
    }

    @Test
    void ownerOverTheLimitCanTransferAWorkspace() {
        TestUser owner = newEnterpriseUser();
        TestUser newOwner = newUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        newWorkspace(owner);
        addMember(owner, workspace, newOwner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        transfer(owner, workspace, newOwner).expectStatus().isOk();
    }

    @Test
    void parallelTransfersGiveOneWorkspace() throws Exception {
        for (int round = 0; round < 20; round++) {
            TestUser firstOwner = newUser();
            TestUser secondOwner = newUser();
            TestUser newOwner = newUser();
            String first = newWorkspace(firstOwner);
            String second = newWorkspace(secondOwner);
            addMember(firstOwner, first, newOwner);
            addMember(secondOwner, second, newOwner);

            assertThat(Parallel.run(List.of(
                () -> status(transfer(firstOwner, first, newOwner)),
                () -> status(transfer(secondOwner, second, newOwner))
            ))).containsExactlyInAnyOrder(200, 422);
        }
    }
}
