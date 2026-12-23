package com.docket.docket.notification.listeners;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.docket.docket.notification.enums.NotificationType;
import com.docket.docket.notification.services.NotificationSender;
import com.docket.docket.notification.services.NotificationSubject;
import com.docket.docket.ticket.events.CommentCreatedEvent;
import com.docket.docket.ticket.events.TicketAssignedEvent;
import com.docket.docket.ticket.events.UsersMentionedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TicketNotificationListener {

    private final NotificationSender sender;

    @EventListener
    void on(UsersMentionedEvent event) {
        NotificationSubject subject = event.commentId() == null
            ? NotificationSubject.ticket(event.ticketId())
            : NotificationSubject.comment(event.ticketId(), event.commentId());
        sender.send(NotificationType.MENTIONED, subject, event.actorId(), event.userIds());
    }

    @EventListener
    void on(TicketAssignedEvent event) {
        sender.send(
            NotificationType.ASSIGNED,
            NotificationSubject.ticket(event.ticketId()),
            event.actorId(),
            List.of(event.assigneeId())
        );
    }

    @EventListener
    void on(CommentCreatedEvent event) {
        List<UUID> recipientIds = Stream.of(event.ticketCreatorId(), event.ticketAssigneeId())
            .filter(Objects::nonNull)
            .filter(id -> !event.mentionedUserIds().contains(id))
            .toList();
        sender.send(
            NotificationType.COMMENTED,
            NotificationSubject.comment(event.ticketId(), event.commentId()),
            event.actorId(),
            recipientIds
        );
    }
}
