package com.docket.docket.workspace.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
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
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.InvitationDto;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.services.InvitationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/invitations")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;

    @GetMapping
    ApiResponse<PageDto<InvitationDto>> listMine(@Valid PageQuery page, @CurrentUser User user) {
        return ApiResponse.ok(invitationService.listMine(user, page));
    }

    @PostMapping("/{invitationId}/accept")
    ApiResponse<WorkspaceDto> accept(@PathVariable UUID invitationId, @CurrentUser User user) {
        return ApiResponse.ok(invitationService.accept(invitationId, user));
    }

    @PostMapping("/{invitationId}/decline")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void decline(@PathVariable UUID invitationId, @CurrentUser User user) {
        invitationService.decline(invitationId, user);
    }
}
