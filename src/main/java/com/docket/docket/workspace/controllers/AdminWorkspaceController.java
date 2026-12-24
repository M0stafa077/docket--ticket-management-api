package com.docket.docket.workspace.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.workspace.dtos.AdminWorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceMemberDto;
import com.docket.docket.workspace.services.WorkspaceMemberService;
import com.docket.docket.workspace.services.WorkspaceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminWorkspaceController {

    private final WorkspaceService workspaceService;
    private final WorkspaceMemberService memberService;

    @GetMapping("/users/{userId}/workspaces")
    ApiResponse<PageDto<WorkspaceDto>> listForUser(@PathVariable UUID userId, @Valid PageQuery page) {
        return ApiResponse.ok(workspaceService.listForUser(userId, page));
    }

    @GetMapping("/workspaces")
    ApiResponse<PageDto<AdminWorkspaceDto>> list(@Valid PageQuery page) {
        return ApiResponse.ok(workspaceService.listAll(page));
    }

    @GetMapping("/workspaces/{workspaceId}/members")
    ApiResponse<PageDto<WorkspaceMemberDto>> listMembers(@PathVariable UUID workspaceId, @Valid PageQuery page) {
        return ApiResponse.ok(memberService.listForAdmin(workspaceId, page));
    }
}
