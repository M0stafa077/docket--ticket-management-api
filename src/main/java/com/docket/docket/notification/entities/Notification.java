package com.docket.docket.notification.entities;

import java.time.Instant;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.notification.dtos.NotificationDto;
import com.docket.docket.notification.dtos.NotificationProjectDto;
import com.docket.docket.notification.dtos.NotificationTicketDto;
import com.docket.docket.notification.enums.NotificationType;
import com.docket.docket.project.entities.Project;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketComment;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TicketComment comment;

    private Instant readAt;

    public static Notification of(
        NotificationType type,
        User recipient,
        User actor,
        Project project,
        Ticket ticket,
        TicketComment comment
    ) {
        Notification notification = new Notification();
        notification.type = type;
        notification.recipient = recipient;
        notification.actor = actor;
        notification.project = project;
        notification.ticket = ticket;
        notification.comment = comment;
        return notification;
    }

    public NotificationDto toDto() {
        return new NotificationDto(
            getId(),
            type,
            actor.toSummaryDto(),
            projectDto(),
            ticketDto(),
            comment == null ? null : comment.getId(),
            readAt,
            getCreatedAt()
        );
    }

    private NotificationProjectDto projectDto() {
        Project shown = ticket == null ? project : ticket.getProject();
        return new NotificationProjectDto(shown.getId(), shown.getName(), shown.getSlug(), shown.getKey());
    }

    private NotificationTicketDto ticketDto() {
        if (ticket == null) return null;

        return new NotificationTicketDto(
            ticket.getId(),
            ticket.getNumber(),
            ticket.key(),
            ticket.getTitle(),
            ticket.getStatus()
        );
    }
}
