package com.docket.docket.notification.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.notification.dtos.NotificationDto;
import com.docket.docket.notification.dtos.UnreadCountDto;
import com.docket.docket.notification.entities.Notification;
import com.docket.docket.notification.exceptions.NotificationNotFoundException;
import com.docket.docket.notification.repositories.NotificationRepository;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.services.WorkspaceAccess;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final NotificationRepository notifications;
    private final WorkspaceAccess access;

    @Transactional(readOnly = true)
    public PageDto<NotificationDto> list(UUID workspaceId, boolean unreadOnly, PageQuery page, User user) {
        access.membershipOf(workspaceId, user);
        return PageDto.of(notifications.findVisible(
            workspaceId,
            user.getId(),
            unreadOnly,
            AssigneeRepository.ALL_PROJECTS_ROLES,
            page.toPageable(NEWEST_FIRST)
        ).map(Notification::toDto));
    }

    @Transactional(readOnly = true)
    public UnreadCountDto unreadCount(UUID workspaceId, User user) {
        access.membershipOf(workspaceId, user);
        return new UnreadCountDto(
            notifications.countVisibleUnread(workspaceId, user.getId(), AssigneeRepository.ALL_PROJECTS_ROLES));
    }

    @Transactional
    public void markRead(UUID workspaceId, UUID notificationId, User user) {
        access.membershipOf(workspaceId, user);
        if (!notifications.isVisible(
                notificationId, workspaceId, user.getId(), AssigneeRepository.ALL_PROJECTS_ROLES)) {
            throw new NotificationNotFoundException();
        }
        notifications.markRead(notificationId, Instant.now());
    }

    @Transactional
    public void markAllRead(UUID workspaceId, User user) {
        access.membershipOf(workspaceId, user);
        notifications.markAllRead(workspaceId, user.getId(), Instant.now());
    }
}
