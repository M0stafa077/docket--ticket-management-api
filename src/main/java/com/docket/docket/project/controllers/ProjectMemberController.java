package com.docket.docket.project.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.docket.docket.project.dtos.ProjectMemberDto;
import com.docket.docket.project.services.ProjectMemberService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    @GetMapping
    ApiResponse<PageDto<ProjectMemberDto>> list(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectMemberService.listMembers(workspaceId, projectId, page, user));
    }

    @PostMapping
    ApiResponse<AddedDto> add(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid @RequestBody UserIdsRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectMemberService.addMembers(workspaceId, projectId, request.userIds(), user));
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID userId,
        @CurrentUser User user
    ) {
        projectMemberService.removeMember(workspaceId, projectId, userId, user);
    }
}
