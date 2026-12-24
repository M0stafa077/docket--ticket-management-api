package com.docket.docket.plan;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import com.docket.docket.plan.annotations.AllowedWhenReadOnly;
import com.docket.docket.plan.exceptions.WorkspaceReadOnlyException;
import com.docket.docket.plan.services.ReadOnlyRule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReadOnlyInterceptor implements HandlerInterceptor {

    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final WorkspaceOwners owners;
    private final ReadOnlyRule rule;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (READ_METHODS.contains(request.getMethod()) || isAllowed(handler)) {
            return true;
        }
        if (workspaceIdOf(request).filter(id -> isLockedFor(id, request.getUserPrincipal())).isPresent()) {
            throw new WorkspaceReadOnlyException();
        }
        return true;
    }

    private static boolean isAllowed(Object handler) {
        return handler instanceof HandlerMethod method && method.hasMethodAnnotation(AllowedWhenReadOnly.class);
    }

    private static Optional<UUID> workspaceIdOf(HttpServletRequest request) {
        if (request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) instanceof Map<?, ?> variables
                && variables.get("workspaceId") instanceof String id) {
            return toUuid(id);
        }
        return Optional.empty();
    }

    private static Optional<UUID> toUuid(String id) {
        try {
            return Optional.of(UUID.fromString(id.trim()));
        } catch (IllegalArgumentException notAnId) {
            return Optional.empty();
        }
    }

    private boolean isLockedFor(UUID workspaceId, Principal caller) {
        return owners.ownerOf(workspaceId).filter(rule::isReadOnly).isPresent()
            && owners.isMember(workspaceId, UUID.fromString(caller.getName()));
    }
}
