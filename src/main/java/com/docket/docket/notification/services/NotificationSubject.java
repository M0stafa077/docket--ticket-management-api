package com.docket.docket.notification.services;

import java.util.UUID;

public record NotificationSubject(UUID projectId, UUID ticketId, UUID commentId) {

    public static NotificationSubject project(UUID projectId) {
        return new NotificationSubject(projectId, null, null);
    }

    public static NotificationSubject ticket(UUID ticketId) {
        return new NotificationSubject(null, ticketId, null);
    }

    public static NotificationSubject comment(UUID ticketId, UUID commentId) {
        return new NotificationSubject(null, ticketId, commentId);
    }
}
