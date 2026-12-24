package com.docket.docket.ticket.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.ticket.dtos.MyTicketDto;
import com.docket.docket.ticket.dtos.MyTicketFilter;
import com.docket.docket.ticket.services.TicketSearchService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/my-tickets")
@RequiredArgsConstructor
public class MyTicketController {

    private final TicketSearchService ticketSearchService;

    @GetMapping
    ApiResponse<PageDto<MyTicketDto>> list(
        @PathVariable UUID workspaceId,
        MyTicketFilter filter,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketSearchService.myTickets(workspaceId, filter, page, user));
    }
}
