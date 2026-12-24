package com.docket.docket.workspace.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.InvitationDto;
import com.docket.docket.workspace.dtos.InviteRequest;
import com.docket.docket.workspace.services.InvitationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/invitations")
@RequiredArgsConstructor
public class WorkspaceInvitationController {

    private final InvitationService invitationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<InvitationDto> invite(
        @PathVariable UUID workspaceId,
        @Valid @RequestBody InviteRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(invitationService.invite(workspaceId, request, user));
    }

    @GetMapping
    ApiResponse<PageDto<InvitationDto>> list(
        @PathVariable UUID workspaceId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(invitationService.listForWorkspace(workspaceId, page, user));
    }

    @DeleteMapping("/{invitationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@PathVariable UUID workspaceId, @PathVariable UUID invitationId, @CurrentUser User user) {
        invitationService.revoke(workspaceId, invitationId, user);
    }
}
