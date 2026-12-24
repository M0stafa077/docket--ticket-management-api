package com.docket.docket.ticket.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.ticket.dtos.AssigneeRequest;
import com.docket.docket.ticket.dtos.CreateTicketRequest;
import com.docket.docket.ticket.dtos.DueDateRequest;
import com.docket.docket.ticket.dtos.ParentRequest;
import com.docket.docket.ticket.dtos.TicketChangeDto;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.dtos.TicketFilter;
import com.docket.docket.ticket.dtos.TicketSectionDto;
import com.docket.docket.ticket.dtos.TicketSectionQuery;
import com.docket.docket.ticket.dtos.TicketSummaryDto;
import com.docket.docket.ticket.dtos.UpdateTicketRequest;
import com.docket.docket.ticket.services.TicketSearchService;
import com.docket.docket.ticket.services.TicketService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final TicketSearchService ticketSearchService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<TicketDto> create(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid @RequestBody CreateTicketRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.create(workspaceId, projectId, request, user));
    }

    @GetMapping
    ApiResponse<PageDto<TicketSummaryDto>> list(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        TicketFilter filter,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketSearchService.list(workspaceId, projectId, filter, page, user));
    }

    @GetMapping("/sections")
    ApiResponse<PageDto<TicketSectionDto>> sections(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @Valid TicketSectionQuery section,
        TicketFilter filter,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketSearchService.sections(workspaceId, projectId, section.type(), filter, page, user));
    }

    @GetMapping("/{ticketId}")
    ApiResponse<TicketDto> get(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.get(workspaceId, projectId, ticketId, user));
    }

    @PatchMapping("/{ticketId}")
    ApiResponse<TicketDto> update(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid @RequestBody UpdateTicketRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.update(workspaceId, projectId, ticketId, request, user));
    }

    @DeleteMapping("/{ticketId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @CurrentUser User user
    ) {
        ticketService.delete(workspaceId, projectId, ticketId, user);
    }

    @PutMapping("/{ticketId}/due-date")
    ApiResponse<TicketDto> setDueDate(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid @RequestBody DueDateRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.setDueDate(workspaceId, projectId, ticketId, request.dueDate(), user));
    }

    @DeleteMapping("/{ticketId}/due-date")
    ApiResponse<TicketDto> clearDueDate(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.clearDueDate(workspaceId, projectId, ticketId, user));
    }

    @PutMapping("/{ticketId}/assignee")
    ApiResponse<TicketDto> assign(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid @RequestBody AssigneeRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.assign(workspaceId, projectId, ticketId, request.userId(), user));
    }

    @DeleteMapping("/{ticketId}/assignee")
    ApiResponse<TicketDto> unassign(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.unassign(workspaceId, projectId, ticketId, user));
    }

    @PutMapping("/{ticketId}/parent")
    ApiResponse<TicketDto> setParent(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid @RequestBody ParentRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.setParent(workspaceId, projectId, ticketId, request.parentId(), user));
    }

    @DeleteMapping("/{ticketId}/parent")
    ApiResponse<TicketDto> removeParent(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.removeParent(workspaceId, projectId, ticketId, user));
    }

    @GetMapping("/{ticketId}/sub-issues")
    ApiResponse<PageDto<TicketSummaryDto>> subIssues(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketSearchService.subIssues(workspaceId, projectId, ticketId, page, user));
    }

    @GetMapping("/{ticketId}/history")
    ApiResponse<PageDto<TicketChangeDto>> history(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.history(workspaceId, projectId, ticketId, page, user));
    }
}
