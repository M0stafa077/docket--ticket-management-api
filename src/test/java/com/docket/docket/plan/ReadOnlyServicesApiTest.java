package com.docket.docket.plan;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class ReadOnlyServicesApiTest extends ApiTest {

    @Test
    void lockedOwnerCannotCreateAWorkspace() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        for (int i = 0; i < 6; i++) {
            newGroup(owner, workspace);
        }
        changePlan(newAdmin(), owner, "PROFESSIONAL").expectStatus().isOk();
        clock.advance(Duration.ofDays(14));

        createWorkspace(owner)
            .expectStatus().isForbidden()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_read_only");
    }

    @Test
    void lockedWorkspaceAcceptsNoNewMember() {
        TestUser owner = newEnterpriseUser();
        TestUser joining = newUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        String invitation = invite(owner, workspace, joining, "MEMBER");
        lock(owner);

        accept(joining, invitation)
            .expectStatus().isForbidden()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_read_only");
    }

    @Test
    void readOnlyComesBeforeTheLimit() {
        TestUser owner = newEnterpriseUser();
        newWorkspace(owner);
        newWorkspace(owner);
        lock(owner);

        createWorkspace(owner)
            .expectStatus().isForbidden()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_read_only");
    }

    @Test
    void invitationWorksAfterTheUnlock() {
        TestUser owner = newEnterpriseUser();
        TestUser joining = newUser();
        String workspace = newWorkspace(owner);
        String extra = newWorkspace(owner);
        String invitation = invite(owner, workspace, joining, "MEMBER");
        lock(owner);
        accept(joining, invitation).expectStatus().isForbidden();

        deleteWorkspace(owner, extra);

        accept(joining, invitation).expectStatus().isOk();
    }

    @Test
    void invitationCanBeDeclined() {
        TestUser owner = newEnterpriseUser();
        TestUser joining = newUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        String invitation = invite(owner, workspace, joining, "MEMBER");
        lock(owner);

        send(HttpMethod.POST, joining, "/invitations/" + invitation + "/decline", Map.of())
            .expectStatus().isNoContent();
    }

    private RestTestClient.ResponseSpec createWorkspace(TestUser user) {
        return send(HttpMethod.POST, user, "/workspaces", Map.of("name", "Second"));
    }
}
