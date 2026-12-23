package com.docket.docket.notification.services;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.notification.entities.Notification;
import com.docket.docket.notification.enums.NotificationType;
import com.docket.docket.notification.repositories.NotificationRepository;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.repositories.ProjectRepository;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketComment;
import com.docket.docket.ticket.repositories.TicketCommentRepository;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class NotificationSender {

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final ProjectRepository projects;
    private final TicketRepository tickets;
    private final TicketCommentRepository comments;

    public void send(NotificationType type, NotificationSubject subject, UUID actorId, Collection<UUID> recipientIds) {
        List<UUID> others = recipientIds.stream()
            .distinct()
            .filter(id -> !id.equals(actorId))
            .toList();
        if (others.isEmpty()) return;

        User actor = users.getReferenceById(actorId);
        Project project = reference(subject.projectId(), projects::getReferenceById);
        Ticket ticket = reference(subject.ticketId(), tickets::getReferenceById);
        TicketComment comment = reference(subject.commentId(), comments::getReferenceById);
        notifications.saveAll(others.stream()
            .map(id -> Notification.of(type, users.getReferenceById(id), actor, project, ticket, comment))
            .toList());
        AfterCommit.run(() -> log.debug(
            "Notifications saved: type={} recipients={} actorId={} subject={}",
            type, others.size(), actorId, subject));
    }

    private static <T> T reference(UUID id, Function<UUID, T> find) {
        return id == null ? null : find.apply(id);
    }
}
