package com.docket.docket.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.docket.docket.support.ApiTest;
import com.docket.docket.support.TestUser;

class ReadOnlyRoutesApiTest extends ApiTest {

    private static final Set<String> ALLOWED = Set.of(
        "DELETE /workspaces/{workspaceId}",
        "POST /workspaces/{workspaceId}/leave",
        "POST /workspaces/{workspaceId}/ownership-transfer",
        "DELETE /workspaces/{workspaceId}/members/{userId}",
        "DELETE /workspaces/{workspaceId}/groups/{groupId}",
        "PUT /workspaces/{workspaceId}/notifications/read",
        "PUT /workspaces/{workspaceId}/notifications/{notificationId}/read"
    );

    private static final Pattern VARIABLE = Pattern.compile("\\{\\w+}");

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping mapping;

    @Test
    void everyOtherWriteRouteIsRefused() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        lock(owner);
        List<String> writes = workspaceRoutes().stream().filter(route -> !route.startsWith("GET ")).toList();
        assertThat(writes).containsAll(ALLOWED);

        List<String> notRefused = writes.stream()
            .filter(route -> !ALLOWED.contains(route))
            .filter(route -> !isReadOnlyError(call(owner, route, workspace)))
            .toList();

        assertThat(notRefused).isEmpty();
    }

    @Test
    void noReadRouteIsRefused() {
        TestUser owner = newEnterpriseUser();
        String workspace = newWorkspace(owner);
        newWorkspace(owner);
        lock(owner);
        List<String> reads = workspaceRoutes().stream().filter(route -> route.startsWith("GET ")).toList();
        assertThat(reads).isNotEmpty();

        List<String> refused = reads.stream()
            .filter(route -> isReadOnlyError(call(owner, route, workspace)))
            .toList();

        assertThat(refused).isEmpty();
    }

    private List<String> workspaceRoutes() {
        return mapping.getHandlerMethods().keySet().stream()
            .flatMap(info -> info.getMethodsCondition().getMethods().stream()
                .flatMap(method -> info.getPatternValues().stream()
                    .filter(path -> path.startsWith("/workspaces/"))
                    .map(path -> method.name() + " " + path)))
            .sorted()
            .toList();
    }

    private RestTestClient.ResponseSpec call(TestUser user, String route, String workspaceId) {
        String[] parts = route.split(" ");
        String path = VARIABLE.matcher(parts[1]).replaceFirst(workspaceId);
        path = VARIABLE.matcher(path).replaceAll(match -> UUID.randomUUID().toString());
        return send(HttpMethod.valueOf(parts[0]), user, path, Map.of());
    }

    private static boolean isReadOnlyError(RestTestClient.ResponseSpec response) {
        byte[] body = response.returnResult(byte[].class).getResponseBody();
        return body != null && new String(body).contains("\"workspace_read_only\"");
    }
}
