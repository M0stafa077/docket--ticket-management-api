package com.docket.docket.notification.listeners;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.docket.docket.notification.enums.NotificationType;
import com.docket.docket.notification.services.NotificationSender;
import com.docket.docket.notification.services.NotificationSubject;
import com.docket.docket.project.events.ProjectMembersAddedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProjectNotificationListener {

    private final NotificationSender sender;

    @EventListener
    void on(ProjectMembersAddedEvent event) {
        sender.send(
            NotificationType.ADDED_TO_PROJECT,
            NotificationSubject.project(event.projectId()),
            event.actorId(),
            event.userIds()
        );
    }
}
