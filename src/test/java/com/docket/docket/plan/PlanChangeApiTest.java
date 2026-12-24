package com.docket.docket.plan;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class PlanChangeApiTest extends ApiTest {

    @Test
    void adminMovesUserToProfessional() {
        TestUser user = newUser();

        changePlan(newAdmin(), user, "PROFESSIONAL")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.plan").isEqualTo("PROFESSIONAL");

        get(user, "/me/plan")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.plan").isEqualTo("PROFESSIONAL")
            .jsonPath("$.data.limits[?(@.name == 'OWNED_WORKSPACES')].max").isEqualTo(5)
            .jsonPath("$.data.limits[?(@.name == 'GROUPS_PER_WORKSPACE')].max").isEqualTo(5)
            .jsonPath("$.data.limits[?(@.name == 'MEMBERS_PER_WORKSPACE')].max").isEqualTo(15);
    }

    @Test
    void enterpriseHasNoMaximums() {
        TestUser user = newUser();

        changePlan(newAdmin(), user, "ENTERPRISE")
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.data.limits.length()").isEqualTo(3)
            .jsonPath("$.data.limits[?(@.max != null)]").isEmpty();
    }

    @Test
    void planAppearsInTheProfile() {
        TestUser user = newUser();
        changePlan(newAdmin(), user, "PROFESSIONAL").expectStatus().isOk();

        get(user, "/me")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.plan").isEqualTo("PROFESSIONAL");
    }

    @Test
    void normalUserCannotChangePlans() {
        TestUser user = newUser();

        changePlan(user, user, "ENTERPRISE")
            .expectStatus().isForbidden()
            .expectBody().jsonPath("$.error.code").isEqualTo("access_denied");
    }

    @Test
    void unknownUserIsNotFound() {
        TestUser unknown = new TestUser(UUID.randomUUID(), "unknown@example.com", "");

        changePlan(newAdmin(), unknown, "PROFESSIONAL")
            .expectStatus().isNotFound()
            .expectBody().jsonPath("$.error.code").isEqualTo("user_not_found");
    }

    @Test
    void unknownPlanIsRejected() {
        changePlan(newAdmin(), newUser(), "GOLD").expectStatus().isBadRequest();
    }

    @Test
    void missingPlanIsRejected() {
        TestUser user = newUser();

        send(HttpMethod.PATCH, newAdmin(), "/admin/users/" + user.id() + "/plan", Map.of())
            .expectStatus().isBadRequest()
            .expectBody().jsonPath("$.error.code").isEqualTo("validation_failed");
    }
}
