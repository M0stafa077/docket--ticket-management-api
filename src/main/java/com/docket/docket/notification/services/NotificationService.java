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
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final NotificationRepository notifications;
    private final TenantAccess access;

    @Transactional(readOnly = true)
    public PageDto<NotificationDto> list(UUID tenantId, boolean unreadOnly, PageQuery page, User user) {
        access.membershipOf(tenantId, user);
        return PageDto.of(notifications.findVisible(
            tenantId,
            user.getId(),
            unreadOnly,
            AssigneeRepository.ALL_PROJECTS_ROLES,
            page.toPageable(NEWEST_FIRST)
        ).map(Notification::toDto));
    }

    @Transactional(readOnly = true)
    public UnreadCountDto unreadCount(UUID tenantId, User user) {
        access.membershipOf(tenantId, user);
        return new UnreadCountDto(
            notifications.countVisibleUnread(tenantId, user.getId(), AssigneeRepository.ALL_PROJECTS_ROLES));
    }

    @Transactional
    public void markRead(UUID tenantId, UUID notificationId, User user) {
        access.membershipOf(tenantId, user);
        if (!notifications.isVisible(
                notificationId, tenantId, user.getId(), AssigneeRepository.ALL_PROJECTS_ROLES)) {
            throw new NotificationNotFoundException();
        }
        notifications.markRead(notificationId, Instant.now());
    }

    @Transactional
    public void markAllRead(UUID tenantId, User user) {
        access.membershipOf(tenantId, user);
        notifications.markAllRead(tenantId, user.getId(), Instant.now());
    }
}
