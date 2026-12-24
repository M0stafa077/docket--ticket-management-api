package com.docket.docket.project.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.dtos.ProjectDto;
import com.docket.docket.project.dtos.ProjectKeyDto;
import com.docket.docket.project.dtos.ProjectRequest;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<ProjectDto> create(
        @PathVariable UUID workspaceId,
        @Valid @RequestBody ProjectRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectService.create(workspaceId, request, user));
    }

    @GetMapping
    ApiResponse<PageDto<ProjectDto>> list(
        @PathVariable UUID workspaceId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectService.list(workspaceId, page, user));
    }

    @GetMapping("/key-suggestion")
    ApiResponse<ProjectKeyDto> suggestKey(
        @PathVariable UUID workspaceId,
        @RequestParam String name,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectService.suggestKey(workspaceId, name, user));
    }

    @GetMapping("/{projectId}")
    ApiResponse<ProjectDto> get(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectService.get(workspaceId, projectId, user));
    }

    @PatchMapping("/{projectId}")
    ApiResponse<ProjectDto> update(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid @RequestBody ProjectRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(projectService.update(workspaceId, projectId, request, user));
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID workspaceId, @PathVariable UUID projectId, @CurrentUser User user) {
        projectService.delete(workspaceId, projectId, user);
    }
}
