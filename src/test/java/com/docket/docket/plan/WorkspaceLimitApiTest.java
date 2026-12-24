package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.Parallel;
import com.docket.docket.support.TestUser;

class WorkspaceLimitApiTest extends ApiTest {

    @Test
    void freeUserCannotCreateASecondWorkspace() {
        TestUser user = newUser();
        newWorkspace(user);

        send(HttpMethod.POST, user, "/workspaces", Map.of("name", "Second"))
            .expectStatus().isEqualTo(422)
            .expectBody()
            .jsonPath("$.error.code").isEqualTo("plan_limit_reached")
            .jsonPath("$.error.message").isEqualTo("Plan limit reached: owned workspaces (maximum 1)");

        get(user, "/workspaces")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.totalItems").isEqualTo(1);
    }

    @Test
    void joinedWorkspacesDoNotCount() {
        TestUser user = newUser();
        for (int i = 0; i < 2; i++) {
            TestUser otherOwner = newUser();
            addMember(otherOwner, newWorkspace(otherOwner), user);
        }

        send(HttpMethod.POST, user, "/workspaces", Map.of("name", "Own"))
            .expectStatus().isCreated();
    }

    @Test
    void professionalUserStopsAtFiveWorkspaces() {
        TestUser user = newUser();
        changePlan(newAdmin(), user, "PROFESSIONAL").expectStatus().isOk();
        for (int i = 0; i < 5; i++) {
            newWorkspace(user);
        }

        send(HttpMethod.POST, user, "/workspaces", Map.of("name", "Sixth"))
            .expectStatus().isEqualTo(422);
    }

    @Test
    void parallelRequestsCreateOneWorkspace() throws Exception {
        for (int round = 0; round < 20; round++) {
            TestUser user = newUser();
            Callable<Integer> create = () -> status(
                send(HttpMethod.POST, user, "/workspaces", Map.of("name", "Workspace")));

            assertThat(Parallel.run(List.of(create, create))).containsExactlyInAnyOrder(201, 422);
        }
    }
}
