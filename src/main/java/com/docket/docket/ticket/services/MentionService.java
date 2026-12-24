package com.docket.docket.ticket.services;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.ticket.dtos.MentionTokens;
import com.docket.docket.ticket.events.UsersMentionedEvent;
import com.docket.docket.ticket.exceptions.MentionWithoutAccessException;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MentionService {

    private final AssigneeRepository assignees;
    private final ApplicationEventPublisher events;

    public Set<User> mentionedIn(UUID projectId, String text, Set<User> current) {
        Set<UUID> userIds = MentionTokens.parseUsers(text);
        Set<User> mentioned = current.stream()
            .filter(user -> userIds.contains(user.getId()))
            .collect(Collectors.toCollection(LinkedHashSet::new));
        Set<UUID> added = new LinkedHashSet<>(userIds);
        mentioned.forEach(user -> added.remove(user.getId()));
        if (added.isEmpty()) return mentioned;

        List<User> found = assignees.findAssignableByIds(projectId, added, AssigneeRepository.ALL_PROJECTS_ROLES);
        if (found.size() != added.size()) {
            throw new MentionWithoutAccessException();
        }
        mentioned.addAll(found);
        return mentioned;
    }

    public void announce(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        UUID commentId,
        User actor,
        Set<User> before,
        Set<User> after
    ) {
        Set<UUID> beforeIds = before.stream().map(User::getId).collect(Collectors.toSet());
        List<UUID> newlyMentioned = after.stream()
            .map(User::getId)
            .filter(id -> !beforeIds.contains(id) && !id.equals(actor.getId()))
            .toList();
        if (newlyMentioned.isEmpty()) return;

        UsersMentionedEvent event =
            new UsersMentionedEvent(workspaceId, projectId, ticketId, commentId, actor.getId(), newlyMentioned);
        events.publishEvent(event);
        AfterCommit.run(() -> log.debug("Users mentioned: {}", event));
    }
}
