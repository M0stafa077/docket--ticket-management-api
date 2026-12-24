package com.docket.docket.support;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.cache.type=none",
        "jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE="
    }
)
@AutoConfigureRestTestClient
@Import(ApiTest.Infrastructure.class)
public abstract class ApiTest {

    private static final String PASSWORD = "password123";

    @TestConfiguration(proxyBeanMethods = false)
    static class Infrastructure {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18-alpine");
        }

        @Bean
        @Primary
        TestClock testClock() {
            return new TestClock();
        }
    }

    @Autowired
    protected TestClock clock;

    @Autowired
    private RestTestClient client;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void resetClock() {
        clock.set(Instant.parse("2027-01-01T10:00:00Z"));
    }

    protected TestUser newUser() {
        String email = UUID.randomUUID() + "@example.com";
        String token = read(
            client.post().uri("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("firstName", "Test", "lastName", "User", "email", email, "password", PASSWORD))
                .exchange(),
            "$.data.accessToken"
        );
        String id = read(get("/me", token), "$.data.id");
        return new TestUser(UUID.fromString(id), email, token);
    }

    protected TestUser newAdmin() {
        TestUser user = newUser();
        jdbc.update("update users set system_role = 'ADMIN' where id = ?", user.id());
        String token = read(
            client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", user.email(), "password", PASSWORD))
                .exchange(),
            "$.data.accessToken"
        );
        return new TestUser(user.id(), user.email(), token);
    }

    protected TestUser newEnterpriseUser() {
        TestUser user = newUser();
        changePlan(newAdmin(), user, "ENTERPRISE").expectStatus().isOk();
        return user;
    }

    protected RestTestClient.ResponseSpec changePlan(TestUser admin, TestUser user, String plan) {
        return send(HttpMethod.PATCH, admin, "/admin/users/" + user.id() + "/plan", Map.of("plan", plan));
    }

    protected String newWorkspace(TestUser owner) {
        return read(send(HttpMethod.POST, owner, "/workspaces", Map.of("name", "Workspace")), "$.data.id");
    }

    protected void deleteWorkspace(TestUser owner, String workspaceId) {
        client.delete().uri("/workspaces/" + workspaceId)
            .headers(headers -> headers.setBearerAuth(owner.token()))
            .exchange()
            .expectStatus().isNoContent();
    }

    protected void newGroup(TestUser owner, String workspaceId) {
        createGroup(owner, workspaceId).expectStatus().isCreated();
    }

    protected RestTestClient.ResponseSpec createGroup(TestUser user, String workspaceId) {
        return send(HttpMethod.POST, user, "/workspaces/" + workspaceId + "/groups",
            Map.of("name", UUID.randomUUID().toString()));
    }

    protected RestTestClient.ResponseSpec createProject(TestUser user, String workspaceId) {
        return send(HttpMethod.POST, user, "/workspaces/" + workspaceId + "/projects",
            Map.of("name", "Project " + UUID.randomUUID().toString().substring(0, 8)));
    }

    protected void lock(TestUser owner) {
        changePlan(newAdmin(), owner, "FREE").expectStatus().isOk();
        clock.advance(Duration.ofDays(14));
    }

    protected void addMember(TestUser owner, String workspaceId, TestUser member) {
        accept(member, invite(owner, workspaceId, member, "MEMBER")).expectStatus().isOk();
    }

    protected String invite(TestUser owner, String workspaceId, TestUser invitee, String role) {
        return read(
            send(HttpMethod.POST, owner, "/workspaces/" + workspaceId + "/invitations",
                Map.of("email", invitee.email(), "role", role)),
            "$.data.id"
        );
    }

    protected RestTestClient.ResponseSpec accept(TestUser invitee, String invitationId) {
        return send(HttpMethod.POST, invitee, "/invitations/" + invitationId + "/accept", Map.of());
    }

    protected RestTestClient.ResponseSpec transfer(TestUser owner, String workspaceId, TestUser newOwner) {
        return send(HttpMethod.POST, owner, "/workspaces/" + workspaceId + "/ownership-transfer",
            Map.of("userId", newOwner.id()));
    }

    protected RestTestClient.ResponseSpec leave(TestUser member, String workspaceId) {
        return send(HttpMethod.POST, member, "/workspaces/" + workspaceId + "/leave", Map.of());
    }

    protected RestTestClient.ResponseSpec get(TestUser user, String path) {
        return get(path, user.token());
    }

    protected RestTestClient.ResponseSpec send(HttpMethod method, TestUser user, String path, Object body) {
        return client.method(method).uri(path)
            .headers(headers -> headers.setBearerAuth(user.token()))
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange();
    }

    protected static int status(RestTestClient.ResponseSpec response) {
        return response.returnResult(byte[].class).getStatus().value();
    }

    protected static String read(RestTestClient.ResponseSpec response, String path) {
        byte[] body = response.expectStatus().is2xxSuccessful().expectBody().returnResult().getResponseBody();
        return JsonPath.read(new String(body), path).toString();
    }

    private RestTestClient.ResponseSpec get(String path, String token) {
        return client.get().uri(path).headers(headers -> headers.setBearerAuth(token)).exchange();
    }
}
