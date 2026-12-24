package com.docket.docket.project.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.dtos.ProjectDto;
import com.docket.docket.project.services.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin/workspaces/{workspaceId}/projects")
@RequiredArgsConstructor
public class AdminProjectController {

    private final ProjectService projectService;

    @GetMapping
    ApiResponse<PageDto<ProjectDto>> list(@PathVariable UUID workspaceId, @Valid PageQuery page) {
        return ApiResponse.ok(projectService.listForAdmin(workspaceId, page));
    }
}
