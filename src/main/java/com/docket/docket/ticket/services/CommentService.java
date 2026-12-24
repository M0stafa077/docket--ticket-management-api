package com.docket.docket.ticket.services;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.ticket.dtos.CommentDto;
import com.docket.docket.ticket.dtos.CreateCommentRequest;
import com.docket.docket.ticket.dtos.TicketMentionDto;
import com.docket.docket.ticket.dtos.UpdateCommentRequest;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketComment;
import com.docket.docket.ticket.events.CommentCreatedEvent;
import com.docket.docket.ticket.exceptions.CommentDeletedException;
import com.docket.docket.ticket.exceptions.CommentNotFoundException;
import com.docket.docket.ticket.exceptions.NotCommentAuthorException;
import com.docket.docket.ticket.exceptions.TicketNotFoundException;
import com.docket.docket.ticket.repositories.CommentMention;
import com.docket.docket.ticket.repositories.ReplyCount;
import com.docket.docket.ticket.repositories.TicketCommentRepository;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.services.WorkspaceAccess;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private static final Sort OLDEST_FIRST = Sort.by("createdAt");

    private final TicketCommentRepository comments;
    private final TicketRepository tickets;
    private final ProjectService projectService;
    private final WorkspaceAccess access;
    private final MentionService mentionService;
    private final TicketMentionService ticketMentionService;
    private final ApplicationEventPublisher events;

    @Transactional
    public CommentDto create(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        CreateCommentRequest request,
        User user
    ) {
        projectService.requireAccess(workspaceId, projectId, user);
        Ticket ticket = tickets.pessimisticReadLockByIdAndProjectId(ticketId, projectId)
            .orElseThrow(TicketNotFoundException::new);
        TicketComment parent = request.parentId() == null ? null : lockParent(ticketId, request.parentId());
        Set<User> mentioned = mentionService.mentionedIn(projectId, request.text(), Set.of());
        ticketMentionService.requireInProject(projectId, request.text(), "");
        TicketComment comment = comments.saveAndFlush(TicketComment.of(ticket, parent, user, request.text(), mentioned));
        mentionService.announce(workspaceId, projectId, ticketId, comment.getId(), user, Set.of(), mentioned);
        events.publishEvent(
            new CommentCreatedEvent(
                workspaceId,
                projectId,
                ticketId,
                comment.getId(),
                user.getId(),
                ticket.getCreatedBy().getId(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().getId(),
                mentioned.stream().map(User::getId).toList()
            )
        );
        return comment.toDto(0, ticketMentionService.mentionsIn(projectId, request.text()));
    }

    @Transactional(readOnly = true)
    public PageDto<CommentDto> list(UUID workspaceId, UUID projectId, UUID ticketId, PageQuery page, User user) {
        requireTicket(workspaceId, projectId, ticketId, user);
        return toDtos(projectId, comments.findByTicketIdAndParentIsNull(ticketId, page.toPageable(OLDEST_FIRST)));
    }

    @Transactional(readOnly = true)
    public PageDto<CommentDto> replies(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        UUID commentId,
        PageQuery page,
        User user
    ) {
        requireTicket(workspaceId, projectId, ticketId, user);
        if (!comments.existsByIdAndTicketId(commentId, ticketId)) {
            throw new CommentNotFoundException();
        }
        return toDtos(projectId, comments.findByParentId(commentId, page.toPageable(OLDEST_FIRST)));
    }

    @Transactional
    public CommentDto edit(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        UUID commentId,
        UpdateCommentRequest request,
        User user
    ) {
        TicketComment comment = lockComment(workspaceId, projectId, ticketId, commentId, user);
        if (!comment.isWrittenBy(user)) {
            throw new NotCommentAuthorException();
        }
        if (comment.isDeleted()) {
            throw new CommentDeletedException();
        }
        if (!comment.hasText(request.text())) {
            Set<User> before = comment.mentionedUsers();
            Set<User> after = mentionService.mentionedIn(projectId, request.text(), before);
            ticketMentionService.requireInProject(projectId, request.text(), comment.getText());
            comment.edit(request.text(), after);
            mentionService.announce(workspaceId, projectId, ticketId, commentId, user, before, after);
        }
        return comments.saveAndFlush(comment).toDto(
            comments.countByParentId(commentId),
            ticketMentionService.mentionsIn(projectId, request.text())
        );
    }

    @Transactional
    public void delete(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        UUID commentId,
        boolean withReplies,
        User user
    ) {
        if (withReplies) {
            access.require(workspaceId, user, WorkspacePermission.DELETE_ANY_COMMENT);
        }
        TicketComment comment = lockComment(workspaceId, projectId, ticketId, commentId, user);
        String outcome;
        if (withReplies) {
            comments.delete(comment);
            outcome = "thread_removed";
        } else {
            if (!comment.isWrittenBy(user) && !canDeleteAnyComment(workspaceId, user)) {
                throw new NotCommentAuthorException();
            }
            if (comments.existsByParentId(commentId)) {
                comment.markDeleted();
                outcome = "marked_deleted";
            } else {
                comments.delete(comment);
                outcome = "removed";
            }
        }
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Comment deleted: outcome={} userId={} workspaceId={} projectId={} ticketId={} commentId={}",
            outcome, userId, workspaceId, projectId, ticketId, commentId));
    }

    private boolean canDeleteAnyComment(UUID workspaceId, User user) {
        return access.membershipOf(workspaceId, user).getRole().can(WorkspacePermission.DELETE_ANY_COMMENT);
    }

    private TicketComment lockParent(UUID ticketId, UUID parentId) {
        TicketComment parent = comments.pessimisticReadLockByIdAndTicketId(parentId, ticketId)
            .orElseThrow(CommentNotFoundException::new);
        if (parent.isDeleted()) {
            throw new CommentDeletedException();
        }
        return parent;
    }

    private TicketComment lockComment(UUID workspaceId, UUID projectId, UUID ticketId, UUID commentId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        tickets.pessimisticReadLockByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
        return comments.pessimisticWriteLockByIdAndTicketId(commentId, ticketId)
            .orElseThrow(CommentNotFoundException::new);
    }

    private void requireTicket(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        if (!tickets.existsByIdAndProjectId(ticketId, projectId)) {
            throw new TicketNotFoundException();
        }
    }

    private PageDto<CommentDto> toDtos(UUID projectId, Page<TicketComment> page) {
        List<UUID> ids = page.map(TicketComment::getId).getContent();
        if (ids.isEmpty()) return PageDto.of(page.map(comment -> comment.toDto(0, List.of())));

        Map<UUID, Long> counts = comments.countRepliesByParentIds(ids).stream()
            .collect(Collectors.toMap(ReplyCount::parentId, ReplyCount::count));
        Map<UUID, List<UserSummaryDto>> mentions = comments.findMentionsByCommentIds(ids).stream()
            .collect(Collectors.groupingBy(
                CommentMention::commentId,
                Collectors.mapping(mention -> mention.user().toSummaryDto(), Collectors.toList())
            ));
        Map<String, List<TicketMentionDto>> ticketMentions = ticketMentionService.mentionsByText(
            projectId, page.stream().map(TicketComment::getText).toList());
        return PageDto.of(page.map(comment -> comment.toDto(
            counts.getOrDefault(comment.getId(), 0L),
            mentions.getOrDefault(comment.getId(), List.of()),
            ticketMentions.getOrDefault(comment.getText(), List.of())
        )));
    }
}
