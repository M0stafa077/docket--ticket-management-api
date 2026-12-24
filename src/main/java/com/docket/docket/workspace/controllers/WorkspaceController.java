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
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceRequest;
import com.docket.docket.workspace.services.WorkspaceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<WorkspaceDto> create(
        @Valid @RequestBody WorkspaceRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(workspaceService.create(request.name(), user));
    }

    @GetMapping
    ApiResponse<PageDto<WorkspaceDto>> list(@Valid PageQuery page, @CurrentUser User user) {
        return ApiResponse.ok(workspaceService.list(user, page));
    }

    @GetMapping("/{workspaceId}/plan")
    ApiResponse<PlanDto> plan(@PathVariable UUID workspaceId, @CurrentUser User user) {
        return ApiResponse.ok(workspaceService.planOf(workspaceId, user));
    }

    @PatchMapping("/{workspaceId}")
    ApiResponse<WorkspaceDto> rename(@PathVariable UUID workspaceId, @Valid @RequestBody WorkspaceRequest request,
            @CurrentUser User user) {
        return ApiResponse.ok(workspaceService.rename(workspaceId, request.name(), user));
    }

    @DeleteMapping("/{workspaceId}")
    @AllowedWhenReadOnly
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID workspaceId, @CurrentUser User user) {
        workspaceService.delete(workspaceId, user);
    }
}
