package com.docket.docket.project.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.group.dtos.GroupDto;
import com.docket.docket.project.services.ProjectMemberService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/groups")
@RequiredArgsConstructor
public class ProjectGroupController {

    private final ProjectMemberService projectMemberService;

    @GetMapping
    ApiResponse<PageDto<GroupDto>> list(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectMemberService.listGroups(workspaceId, projectId, page, user));
    }

    @PostMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void link(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID groupId,
        @CurrentUser User user
    ) {
        projectMemberService.linkGroup(workspaceId, projectId, groupId, user);
    }

    @DeleteMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unlink(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID groupId,
        @CurrentUser User user
    ) {
        projectMemberService.unlinkGroup(workspaceId, projectId, groupId, user);
    }
}
