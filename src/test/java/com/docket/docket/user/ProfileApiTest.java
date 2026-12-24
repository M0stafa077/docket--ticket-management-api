package com.docket.docket.user;

import org.junit.jupiter.api.Test;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class ProfileApiTest extends ApiTest {

    @Test
    void newUserReadsTheirProfile() {
        TestUser user = newUser();

        get(user, "/me")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.email").isEqualTo(user.email());
    }
}
