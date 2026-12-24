package com.docket.docket.notification.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.notification.dtos.NotificationDto;
import com.docket.docket.notification.dtos.UnreadCountDto;
import com.docket.docket.notification.services.NotificationService;
import com.docket.docket.plan.annotations.AllowedWhenReadOnly;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    ApiResponse<PageDto<NotificationDto>> list(
        @PathVariable UUID workspaceId,
        @RequestParam(defaultValue = "false") boolean unread,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(notificationService.list(workspaceId, unread, page, user));
    }

    @GetMapping("/unread-count")
    ApiResponse<UnreadCountDto> unreadCount(@PathVariable UUID workspaceId, @CurrentUser User user) {
        return ApiResponse.ok(notificationService.unreadCount(workspaceId, user));
    }

    @PutMapping("/{notificationId}/read")
    @AllowedWhenReadOnly
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markRead(@PathVariable UUID workspaceId, @PathVariable UUID notificationId, @CurrentUser User user) {
        notificationService.markRead(workspaceId, notificationId, user);
    }

    @PutMapping("/read")
    @AllowedWhenReadOnly
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markAllRead(@PathVariable UUID workspaceId, @CurrentUser User user) {
        notificationService.markAllRead(workspaceId, user);
    }
}
