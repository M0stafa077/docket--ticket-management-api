package com.docket.docket.ticket.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.services.TicketService;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/tickets")
@RequiredArgsConstructor
public class TicketKeyController {

    private final TicketService ticketService;

    @GetMapping("/by-key/{ticketKey}")
    ApiResponse<TicketDto> getByKey(
        @PathVariable UUID workspaceId,
        @PathVariable String ticketKey,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(ticketService.getByKey(workspaceId, ticketKey, user));
    }
}
