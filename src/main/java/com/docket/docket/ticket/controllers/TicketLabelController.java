package com.docket.docket.ticket.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.ticket.services.LabelService;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/tickets/{ticketId}/labels")
@RequiredArgsConstructor
public class TicketLabelController {

    private final LabelService labelService;

    @PostMapping("/{labelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void add(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @PathVariable UUID labelId,
        @CurrentUser User user
    ) {
        labelService.addToTicket(workspaceId, projectId, ticketId, labelId, user);
    }

    @DeleteMapping("/{labelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @PathVariable UUID labelId,
        @CurrentUser User user
    ) {
        labelService.removeFromTicket(workspaceId, projectId, ticketId, labelId, user);
    }
}
