package com.docket.docket.plan;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class GracePeriodApiTest extends ApiTest {

    @Test
    void downgradeOverALimitStartsFourteenDays() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        newWorkspace(owner);

        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEqualTo("2027-01-15T10:00:00Z");
    }

    @Test
    void downgradeThatFitsStartsNoGracePeriod() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);

        changePlan(newAdmin(), owner, "FREE")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEmpty();
    }

    @Test
    void samePlanAgainKeepsTheDate() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();
        clock.advance(Duration.ofDays(3));

        changePlan(newAdmin(), owner, "FREE")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEqualTo("2027-01-15T10:00:00Z");
    }

    @Test
    void upgradeThatFitsClearsTheDate() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        changePlan(newAdmin(), owner, "PROFESSIONAL")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEmpty();
    }

    @Test
    void upgradeThatIsStillTooSmallStartsAgain() {
        TestUser owner = newEnterpriseUser();
        for (int i = 0; i < 6; i++) {
            newWorkspace(owner);
        }
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();
        clock.advance(Duration.ofDays(10));

        changePlan(newAdmin(), owner, "PROFESSIONAL")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEqualTo("2027-01-25T10:00:00Z");
    }

    @Test
    void gettingUnderTheLimitHidesTheDate() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        String extra = newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        deleteWorkspace(owner, extra);

        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.graceEndsAt").isEmpty();
    }

    @Test
    void notReadOnlyBeforeTheEnd() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        clock.advance(Duration.ofDays(14).minusMinutes(1));

        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.readOnly").isEqualTo(false);
    }

    @Test
    void readOnlyWhenTheGracePeriodEnds() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        String extra = newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();

        clock.advance(Duration.ofDays(14));
        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.readOnly").isEqualTo(true);

        deleteWorkspace(owner, extra);
        get(owner, "/me/plan")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.readOnly").isEqualTo(false);
    }
}
