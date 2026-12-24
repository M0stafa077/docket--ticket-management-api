package com.docket.docket.workspace.controllers;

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
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.plan.annotations.AllowedWhenReadOnly;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.RoleChangeRequest;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceMemberDto;
import com.docket.docket.workspace.dtos.TransferOwnershipRequest;
import com.docket.docket.workspace.services.WorkspaceMemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}")
@RequiredArgsConstructor
public class WorkspaceMemberController {

    private final WorkspaceMemberService memberService;

    @GetMapping("/members")
    ApiResponse<PageDto<WorkspaceMemberDto>> list(
        @PathVariable UUID workspaceId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.list(workspaceId, page, user));
    }

    @PatchMapping("/members/{userId}")
    ApiResponse<WorkspaceMemberDto> changeRole(
        @PathVariable UUID workspaceId,
        @PathVariable UUID userId,
        @Valid @RequestBody RoleChangeRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.changeRole(workspaceId, userId, request.role(), user));
    }

    @DeleteMapping("/members/{userId}")
    @AllowedWhenReadOnly
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable UUID workspaceId, @PathVariable UUID userId, @CurrentUser User user) {
        memberService.remove(workspaceId, userId, user);
    }

    @PostMapping("/leave")
    @AllowedWhenReadOnly
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable UUID workspaceId, @CurrentUser User user) {
        memberService.leave(workspaceId, user);
    }

    @PostMapping("/ownership-transfer")
    @AllowedWhenReadOnly
    ApiResponse<WorkspaceDto> transferOwnership(
        @PathVariable UUID workspaceId,
        @Valid @RequestBody TransferOwnershipRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.transferOwnership(workspaceId, request.userId(), user));
    }
}
