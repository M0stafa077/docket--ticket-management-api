package com.docket.docket.plan;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class ReadOnlyApiTest extends ApiTest {

    @Test
    void lockedWorkspaceRefusesANewProject() {
        TestUser owner = newEnterpriseUser();
        String workspace = lockedWorkspace(owner);

        createProject(owner, workspace)
            .expectStatus().isForbidden()
            .expectBody()
            .jsonPath("$.error.code").isEqualTo("workspace_read_only")
            .jsonPath("$.error.message").isEqualTo("Read-only: the owner is over a plan limit");
    }

    @Test
    void lockedWorkspaceCanBeRead() {
        TestUser owner = newEnterpriseUser();
        String workspace = lockedWorkspace(owner);

        get(owner, "/workspaces/" + workspace + "/projects").expectStatus().isOk();
    }

    @Test
    void strangerGetsNotFound() {
        String workspace = lockedWorkspace(newEnterpriseUser());

        createProject(newUser(), workspace)
            .expectStatus().isNotFound()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_not_found");
    }

    @Test
    void invalidIdIsABadRequest() {
        createProject(newUser(), "abc").expectStatus().isBadRequest();
    }

    @Test
    void spaceBeforeTheIdDoesNotUnlock() {
        TestUser owner = newEnterpriseUser();
        String workspace = lockedWorkspace(owner);

        send(HttpMethod.POST, owner, "/workspaces/ " + workspace + "/projects", Map.of())
            .expectStatus().isForbidden()
            .expectBody().jsonPath("$.error.code").isEqualTo("workspace_read_only");
    }

    @Test
    void everyWorkspaceOfTheOwnerIsLocked() {
        TestUser owner = newEnterpriseUser();
        String first = newWorkspace(owner);
        String second = newWorkspace(owner);
        lock(owner);

        createProject(owner, first).expectStatus().isForbidden();
        createProject(owner, second).expectStatus().isForbidden();
    }

    @Test
    void planOfTheCallerDoesNotMatter() {
        TestUser owner = newEnterpriseUser();
        TestUser admin = newEnterpriseUser();
        TestUser other = newUser();
        String locked = newWorkspace(owner);
        newWorkspace(owner);
        accept(admin, invite(owner, locked, admin, "ADMIN")).expectStatus().isOk();
        String open = newWorkspace(other);
        accept(owner, invite(other, open, owner, "ADMIN")).expectStatus().isOk();
        lock(owner);

        createProject(admin, locked).expectStatus().isForbidden();
        createProject(owner, open).expectStatus().isCreated();
    }

    @Test
    void nothingIsLockedBeforeTheEnd() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();
        clock.advance(Duration.ofDays(14).minusMinutes(1));

        createProject(owner, workspace).expectStatus().isCreated();
    }

    private String lockedWorkspace(TestUser owner) {
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        lock(owner);
        return workspace;
    }
}
