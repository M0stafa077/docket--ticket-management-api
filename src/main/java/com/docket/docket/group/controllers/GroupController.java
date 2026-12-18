package com.docket.docket.group.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.AddedDto;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.common.api.UserIdsRequest;
import com.docket.docket.group.dtos.GroupDto;
import com.docket.docket.group.dtos.GroupRequest;
import com.docket.docket.group.services.GroupService;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tenants/{tenantId}/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<GroupDto> create(
        @PathVariable UUID tenantId,
        @Valid @RequestBody GroupRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(groupService.create(tenantId, request.name(), user));
    }

    @GetMapping
    ApiResponse<PageDto<GroupDto>> list(
        @PathVariable UUID tenantId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(groupService.list(tenantId, page, user));
    }

    @PatchMapping("/{groupId}")
    ApiResponse<GroupDto> rename(
        @PathVariable UUID tenantId,
        @PathVariable UUID groupId,
        @Valid @RequestBody GroupRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(groupService.rename(tenantId, groupId, request.name(), user));
    }

    @DeleteMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID tenantId, @PathVariable UUID groupId, @CurrentUser User user) {
        groupService.delete(tenantId, groupId, user);
    }

    @GetMapping("/{groupId}/members")
    ApiResponse<PageDto<UserSummaryDto>> listMembers(
        @PathVariable UUID tenantId,
        @PathVariable UUID groupId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(groupService.listMembers(tenantId, groupId, page, user));
    }

    @PostMapping("/{groupId}/members")
    ApiResponse<AddedDto> addMembers(
        @PathVariable UUID tenantId,
        @PathVariable UUID groupId,
        @Valid @RequestBody UserIdsRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(groupService.addMembers(tenantId, groupId, request.userIds(), user));
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeMember(
        @PathVariable UUID tenantId,
        @PathVariable UUID groupId,
        @PathVariable UUID userId,
        @CurrentUser User user
    ) {
        groupService.removeMember(tenantId, groupId, userId, user);
    }
}
