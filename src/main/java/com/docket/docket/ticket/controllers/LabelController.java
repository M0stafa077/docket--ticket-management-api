package com.docket.docket.ticket.controllers;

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
import com.docket.docket.ticket.dtos.ImportLabelsRequest;
import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.dtos.LabelRequest;
import com.docket.docket.ticket.services.LabelService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/labels")
@RequiredArgsConstructor
public class LabelController {

    private final LabelService labelService;

    @GetMapping
    ApiResponse<PageDto<LabelDto>> list(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(labelService.list(workspaceId, projectId, page, user));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<LabelDto> create(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid @RequestBody LabelRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(labelService.create(workspaceId, projectId, request.name(), user));
    }

    @PatchMapping("/{labelId}")
    ApiResponse<LabelDto> rename(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID labelId,
        @Valid @RequestBody LabelRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(labelService.rename(workspaceId, projectId, labelId, request.name(), user));
    }

    @DeleteMapping("/{labelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID labelId,
        @CurrentUser User user
    ) {
        labelService.delete(workspaceId, projectId, labelId, user);
    }

    @PostMapping("/import")
    ApiResponse<AddedDto> importFrom(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid @RequestBody ImportLabelsRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(labelService.importFrom(workspaceId, projectId, request.sourceProjectId(), user));
    }
}
