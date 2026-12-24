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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.ticket.dtos.CommentDto;
import com.docket.docket.ticket.dtos.CreateCommentRequest;
import com.docket.docket.ticket.dtos.UpdateCommentRequest;
import com.docket.docket.ticket.services.CommentService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CommentDto> create(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid @RequestBody CreateCommentRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(commentService.create(workspaceId, projectId, ticketId, request, user));
    }

    @GetMapping
    ApiResponse<PageDto<CommentDto>> list(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(commentService.list(workspaceId, projectId, ticketId, page, user));
    }

    @GetMapping("/{commentId}/replies")
    ApiResponse<PageDto<CommentDto>> replies(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @PathVariable UUID commentId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(commentService.replies(workspaceId, projectId, ticketId, commentId, page, user));
    }

    @PatchMapping("/{commentId}")
    ApiResponse<CommentDto> edit(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @PathVariable UUID commentId,
        @Valid @RequestBody UpdateCommentRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(commentService.edit(workspaceId, projectId, ticketId, commentId, request, user));
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
        @PathVariable UUID workspaceId,
        @PathVariable UUID projectId,
        @PathVariable UUID ticketId,
        @PathVariable UUID commentId,
        @RequestParam(defaultValue = "false") boolean withReplies,
        @CurrentUser User user
    ) {
        commentService.delete(workspaceId, projectId, ticketId, commentId, withReplies, user);
    }
}
