package com.docket.docket.ticket.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.ticket.dtos.CreateTicketRequest;
import com.docket.docket.ticket.dtos.SubIssueCountDto;
import com.docket.docket.ticket.dtos.TicketChangeDto;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.dtos.UpdateTicketRequest;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketChange;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.ticket.events.TicketAssignedEvent;
import com.docket.docket.ticket.exceptions.ParentCycleException;
import com.docket.docket.ticket.exceptions.ParentNotFoundException;
import com.docket.docket.ticket.exceptions.SubIssueDepthExceededException;
import com.docket.docket.ticket.exceptions.TicketNotFoundException;
import com.docket.docket.ticket.repositories.TicketChangeRepository;
import com.docket.docket.ticket.repositories.TicketReference;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.services.WorkspaceAccess;
import com.docket.docket.workspace.services.WorkspaceLock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final TicketRepository tickets;
    private final TicketChangeRepository changes;
    private final TicketEditor editor;
    private final ProjectService projectService;
    private final AssigneeService assigneeService;
    private final MentionService mentionService;
    private final TicketMentionService ticketMentionService;
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final ApplicationEventPublisher events;

    @Transactional
    public TicketDto create(UUID workspaceId, UUID projectId, CreateTicketRequest request, User user) {
        if (request.assigneeId() != null) {
            workspaceLock.pessimisticRead(workspaceId);
        }
        projectService.requireAccess(workspaceId, projectId, user);
        int number = projectService.takeTicketNumber(workspaceId, projectId);
        Project project = projectService.findInWorkspace(workspaceId, projectId);
        User assignee = request.assigneeId() == null
            ? null
            : assigneeService.requireAssignable(projectId, request.assigneeId());
        Ticket parent = null;
        if (request.parentId() != null) {
            parent = lockParent(projectId, request.parentId());
            requireDepth(tickets.findAncestorIdsFrom(parent.getId()).size() + 1);
        }
        String body = Objects.requireNonNullElse(request.body(), "");
        Set<User> mentioned = mentionService.mentionedIn(projectId, body, Set.of());
        ticketMentionService.requireInProject(projectId, body, "");
        Ticket ticket = Ticket.of(
            project,
            number,
            request.title(),
            body,
            mentioned,
            Objects.requireNonNullElse(request.status(), TicketStatus.BACKLOG),
            Objects.requireNonNullElse(request.priority(), TicketPriority.NO_PRIORITY),
            request.dueDate(),
            assignee,
            user
        );
        ticket.changeParent(parent);
        tickets.saveAndFlush(ticket);
        mentionService.announce(workspaceId, projectId, ticket.getId(), null, user, Set.of(), mentioned);
        if (assignee != null) {
            events.publishEvent(
                new TicketAssignedEvent(
                    workspaceId,
                    projectId,
                    ticket.getId(),
                    user.getId(),
                    assignee.getId()
                )
            );
        }
        return dtoOf(ticket);
    }

    @Transactional(readOnly = true)
    public TicketDto get(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        return dtoOf(tickets.findByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new));
    }

    @Transactional(readOnly = true)
    public TicketDto getByKey(UUID workspaceId, String ticketKey, User user) {
        access.membershipOf(workspaceId, user);
        TicketReference reference = TicketReference.parse(ticketKey)
            .filter(TicketReference::hasProjectKey)
            .orElseThrow(TicketNotFoundException::new);
        UUID projectId = projectService.findIdByKey(workspaceId, reference.projectKey())
            .filter(id -> projectService.hasAccess(workspaceId, id, user))
            .orElseThrow(TicketNotFoundException::new);
        return dtoOf(tickets.findByProjectIdAndNumber(projectId, reference.number())
            .orElseThrow(TicketNotFoundException::new));
    }

    @Transactional
    public TicketDto setParent(UUID workspaceId, UUID projectId, UUID ticketId, UUID parentId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        projectService.lockInWorkspace(workspaceId, projectId);
        Ticket ticket = lockInProject(projectId, ticketId);
        if (ticket.hasParent(parentId)) return dtoOf(ticket);

        Ticket parent = lockParent(projectId, parentId);
        List<UUID> parentChain = tickets.findAncestorIdsFrom(parent.getId());
        if (parentChain.contains(ticketId)) {
            throw new ParentCycleException();
        }
        requireDepth(parentChain.size() + tickets.subtreeHeight(ticketId));
        ticket.changeParent(parent);
        return dtoOf(tickets.saveAndFlush(ticket));
    }

    @Transactional
    public TicketDto removeParent(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        projectService.lockInWorkspace(workspaceId, projectId);
        Ticket ticket = lockInProject(projectId, ticketId);
        ticket.changeParent(null);
        return dtoOf(tickets.saveAndFlush(ticket));
    }

    @Transactional
    public TicketDto update(UUID workspaceId, UUID projectId, UUID ticketId, UpdateTicketRequest request, User user) {
        boolean setsOpenStatus = request.status() != null && request.status().isOpen();
        if (setsOpenStatus) {
            workspaceLock.pessimisticRead(workspaceId);
        }
        Ticket ticket = lockAccessible(workspaceId, projectId, ticketId, user);
        boolean reopens = setsOpenStatus && !ticket.getStatus().isOpen();
        if (request.title() != null) {
            ticket.changeTitle(request.title());
        }
        if (request.body() != null) {
            Set<User> before = ticket.mentionedUsers();
            Set<User> after = mentionService.mentionedIn(projectId, request.body(), before);
            ticketMentionService.requireInProject(projectId, request.body(), ticket.getBody());
            ticket.changeBody(request.body(), after);
            mentionService.announce(workspaceId, projectId, ticketId, null, user, before, after);
        }
        if (request.status() != null) {
            editor.changeStatus(ticket, request.status(), user);
        }
        if (request.priority() != null) {
            editor.changePriority(ticket, request.priority(), user);
        }
        if (reopens && ticket.getAssignee() != null
            && !assigneeService.isAssignable(projectId, ticket.getAssignee().getId())) {
            editor.unassignAfterAccessLoss(ticket, user);
        }
        return dtoOf(tickets.saveAndFlush(ticket));
    }

    @Transactional
    public TicketDto assign(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        UUID assigneeId,
        User user
    ) {
        workspaceLock.pessimisticRead(workspaceId);
        projectService.requireAccess(workspaceId, projectId, user);
        User assignee = assigneeService.requireAssignable(projectId, assigneeId);
        Ticket ticket = lockInProject(projectId, ticketId);
        boolean assigneeChanges = ticket.getAssignee() == null || !ticket.getAssignee().getId().equals(assigneeId);
        editor.assign(ticket, assignee, user);
        tickets.saveAndFlush(ticket);
        if (assigneeChanges) {
            events.publishEvent(
                new TicketAssignedEvent(
                    workspaceId,
                    projectId,
                    ticketId,
                    user.getId(),
                    assigneeId
                )
            );
        }
        return dtoOf(ticket);
    }

    @Transactional
    public TicketDto unassign(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        Ticket ticket = lockAccessible(workspaceId, projectId, ticketId, user);
        editor.unassign(ticket, user);
        return dtoOf(tickets.saveAndFlush(ticket));
    }

    @Transactional
    public TicketDto setDueDate(UUID workspaceId, UUID projectId, UUID ticketId, LocalDate dueDate, User user) {
        return changeDueDate(workspaceId, projectId, ticketId, dueDate, user);
    }

    @Transactional
    public TicketDto clearDueDate(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        return changeDueDate(workspaceId, projectId, ticketId, null, user);
    }

    @Transactional(readOnly = true)
    public PageDto<TicketChangeDto> history(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        PageQuery page,
        User user
    ) {
        projectService.requireAccess(workspaceId, projectId, user);
        if (!tickets.existsByIdAndProjectId(ticketId, projectId)) {
            throw new TicketNotFoundException();
        }
        return PageDto.of(changes.findByTicketId(ticketId, page.toPageable(NEWEST_FIRST))
            .map(TicketChange::toDto));
    }

    @Transactional
    public void delete(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        access.require(workspaceId, user, WorkspacePermission.DELETE_TICKETS);
        tickets.delete(lockAccessible(workspaceId, projectId, ticketId, user));
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Ticket deleted: userId={} workspaceId={} projectId={} ticketId={}",
            userId, workspaceId, projectId, ticketId));
    }

    private TicketDto changeDueDate(UUID workspaceId, UUID projectId, UUID ticketId, LocalDate dueDate, User user) {
        Ticket ticket = lockAccessible(workspaceId, projectId, ticketId, user);
        editor.changeDueDate(ticket, dueDate, user);
        return dtoOf(tickets.saveAndFlush(ticket));
    }

    private TicketDto dtoOf(Ticket ticket) {
        return ticket.toDto(
            tickets.subIssueCountsOf(List.of(ticket.getId())).getOrDefault(ticket.getId(), SubIssueCountDto.NONE),
            ticketMentionService.mentionsIn(ticket.getProject().getId(), ticket.getBody())
        );
    }

    private Ticket lockParent(UUID projectId, UUID parentId) {
        return tickets.pessimisticReadLockByIdAndProjectId(parentId, projectId)
            .orElseThrow(ParentNotFoundException::new);
    }

    private static void requireDepth(int depth) {
        if (depth > Ticket.MAX_DEPTH) {
            throw new SubIssueDepthExceededException();
        }
    }

    private Ticket lockAccessible(UUID workspaceId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        return lockInProject(projectId, ticketId);
    }

    private Ticket lockInProject(UUID projectId, UUID ticketId) {
        return tickets.pessimisticWriteLockByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
    }
}
