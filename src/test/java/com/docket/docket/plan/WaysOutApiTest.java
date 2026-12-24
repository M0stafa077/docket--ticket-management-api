package com.docket.docket.plan;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class WaysOutApiTest extends ApiTest {

    @Test
    void removingAMemberUnlocks() {
        TestUser owner = newEnterpriseUser();
        TestUser extra = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, extra);
        lock(owner);

        send(HttpMethod.DELETE, owner, "/workspaces/" + workspace + "/members/" + extra.id(), Map.of())
            .expectStatus().isNoContent();

        createProject(owner, workspace).expectStatus().isCreated();
    }

    @Test
    void leavingUnlocks() {
        TestUser owner = newEnterpriseUser();
        TestUser extra = newUser();
        String workspace = newWorkspace(owner);
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, newUser());
        addMember(owner, workspace, extra);
        lock(owner);

        leave(extra, workspace).expectStatus().isNoContent();

        createProject(owner, workspace).expectStatus().isCreated();
    }

    @Test
    void deletingAGroupUnlocks() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newGroup(owner, workspace);
        String extra = read(createGroup(owner, workspace), "$.data.id");
        lock(owner);

        send(HttpMethod.DELETE, owner, "/workspaces/" + workspace + "/groups/" + extra, Map.of())
            .expectStatus().isNoContent();

        createProject(owner, workspace).expectStatus().isCreated();
    }

    @Test
    void transferringAWorkspaceUnlocks() {
        TestUser owner = newEnterpriseUser();
        TestUser newOwner = newUser();
        String kept = newWorkspace(owner);
        String given = newWorkspace(owner);
        addMember(owner, given, newOwner);
        lock(owner);

        transfer(owner, given, newOwner).expectStatus().isOk();

        createProject(owner, kept).expectStatus().isCreated();
    }

    @Test
    void oneNotificationCanBeMarkedAsRead() {
        TestUser owner = newEnterpriseUser();
        TestUser member = newUser();
        String notifications = notificationsOfALockedMember(owner, member);
        String notification = read(get(member, notifications), "$.data.items[0].id");

        send(HttpMethod.PUT, member, notifications + "/" + notification + "/read", Map.of())
            .expectStatus().isNoContent();

        expectUnread(member, notifications, 0);
    }

    @Test
    void allNotificationsCanBeMarkedAsRead() {
        TestUser owner = newEnterpriseUser();
        TestUser member = newUser();
        String notifications = notificationsOfALockedMember(owner, member);

        send(HttpMethod.PUT, member, notifications + "/read", Map.of())
            .expectStatus().isNoContent();

        expectUnread(member, notifications, 0);
    }

    @Test
    void deletingAWorkspaceUnlocks() {
        TestUser owner = newEnterpriseUser();
        String kept = newWorkspace(owner);
        String extra = newWorkspace(owner);
        lock(owner);

        deleteWorkspace(owner, extra);

        createProject(owner, kept).expectStatus().isCreated();
    }

    @Test
    void upgradeUnlocks() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        lock(owner);

        changePlan(newAdmin(), owner, "PROFESSIONAL").expectStatus().isOk();

        createProject(owner, workspace).expectStatus().isCreated();
    }

    @Test
    void oneWayOutIsNotEnoughWhenStillOver() {
        TestUser owner = newEnterpriseUser();
        TestUser extra = newUser();
        String workspace = newWorkspace(owner);
        for (int i = 0; i < 3; i++) {
            addMember(owner, workspace, newUser());
        }
        addMember(owner, workspace, extra);
        lock(owner);

        send(HttpMethod.DELETE, owner, "/workspaces/" + workspace + "/members/" + extra.id(), Map.of())
            .expectStatus().isNoContent();

        createProject(owner, workspace).expectStatus().isForbidden();
    }

    private String notificationsOfALockedMember(TestUser owner, TestUser member) {
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        addMember(owner, workspace, member);
        String project = read(createProject(owner, workspace), "$.data.id");
        send(HttpMethod.POST, owner, "/workspaces/" + workspace + "/projects/" + project + "/members",
            Map.of("userIds", List.of(member.id())))
            .expectStatus().isOk();
        lock(owner);
        String notifications = "/workspaces/" + workspace + "/notifications";
        expectUnread(member, notifications, 1);
        return notifications;
    }

    private void expectUnread(TestUser member, String notifications, int count) {
        get(member, notifications + "/unread-count")
            .expectStatus().isOk()
            .expectBody().jsonPath("$.data.count").isEqualTo(count);
    }
}
