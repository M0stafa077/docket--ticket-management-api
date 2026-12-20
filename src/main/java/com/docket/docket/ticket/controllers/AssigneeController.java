package com.docket.docket.ticket.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.ticket.services.AssigneeService;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tenants/{tenantId}/projects/{projectId}/assignees")
@RequiredArgsConstructor
public class AssigneeController {

    private final AssigneeService assigneeService;

    @GetMapping
    ApiResponse<PageDto<UserSummaryDto>> list(
        @PathVariable UUID tenantId,
        @PathVariable UUID projectId,
        @RequestParam(required = false) String q,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(assigneeService.list(tenantId, projectId, q, page, user));
    }
}
