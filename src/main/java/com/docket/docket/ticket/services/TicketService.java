package com.docket.docket.ticket.services;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.tenant.services.TenantLock;
import com.docket.docket.ticket.dtos.CreateTicketRequest;
import com.docket.docket.ticket.dtos.TicketChangeDto;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.dtos.UpdateTicketRequest;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketChange;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.ticket.exceptions.TicketNotFoundException;
import com.docket.docket.ticket.repositories.TicketChangeRepository;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final TicketRepository tickets;
    private final TicketChangeRepository changes;
    private final ProjectService projectService;
    private final AssigneeService assigneeService;
    private final MentionService mentionService;
    private final TenantAccess access;
    private final TenantLock tenantLock;

    @Transactional
    public TicketDto create(UUID tenantId, UUID projectId, CreateTicketRequest request, User user) {
        if (request.assigneeId() != null) {
            tenantLock.pessimisticRead(tenantId);
        }
        projectService.requireAccess(tenantId, projectId, user);
        Project project = projectService.lockSharedInTenant(tenantId, projectId);
        User assignee = request.assigneeId() == null
            ? null
            : assigneeService.requireAssignable(projectId, request.assigneeId());
        String body = Objects.requireNonNullElse(request.body(), "");
        Set<User> mentioned = mentionService.mentionedIn(projectId, body, Set.of());
        Ticket ticket = tickets.saveAndFlush(Ticket.of(
            project,
            request.title(),
            body,
            mentioned,
            Objects.requireNonNullElse(request.status(), TicketStatus.BACKLOG),
            Objects.requireNonNullElse(request.priority(), TicketPriority.NO_PRIORITY),
            request.dueDate(),
            assignee,
            user
        ));
        mentionService.announce(tenantId, projectId, ticket.getId(), null, user, Set.of(), mentioned);
        return ticket.toDto();
    }

    @Transactional(readOnly = true)
    public TicketDto get(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        return tickets.findByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new).toDto();
    }

    @Transactional
    public TicketDto update(UUID tenantId, UUID projectId, UUID ticketId, UpdateTicketRequest request, User user) {
        boolean setsOpenStatus = request.status() != null && request.status().isOpen();
        if (setsOpenStatus) {
            tenantLock.pessimisticRead(tenantId);
        }
        Ticket ticket = lockAccessible(tenantId, projectId, ticketId, user);
        boolean reopens = setsOpenStatus && !ticket.getStatus().isOpen();
        if (request.title() != null) {
            ticket.changeTitle(request.title());
        }
        if (request.body() != null) {
            Set<User> before = ticket.mentionedUsers();
            Set<User> after = mentionService.mentionedIn(projectId, request.body(), before);
            ticket.changeBody(request.body(), after);
            mentionService.announce(tenantId, projectId, ticketId, null, user, before, after);
        }
        if (request.status() != null) {
            ticket.changeStatus(request.status(), user).ifPresent(changes::save);
        }
        if (request.priority() != null) {
            ticket.changePriority(request.priority(), user).ifPresent(changes::save);
        }
        if (reopens && ticket.getAssignee() != null
            && !assigneeService.isAssignable(projectId, ticket.getAssignee().getId())) {
            changes.save(ticket.unassignAfterAccessLoss(user));
        }
        return tickets.saveAndFlush(ticket).toDto();
    }

    @Transactional
    public TicketDto assign(
        UUID tenantId,
        UUID projectId,
        UUID ticketId,
        UUID assigneeId,
        User user
    ) {
        tenantLock.pessimisticRead(tenantId);
        projectService.requireAccess(tenantId, projectId, user);
        User assignee = assigneeService.requireAssignable(projectId, assigneeId);
        Ticket ticket = lockInProject(projectId, ticketId);
        ticket.assignTo(assignee, user).ifPresent(changes::save);
        return tickets.saveAndFlush(ticket).toDto();
    }

    @Transactional
    public TicketDto unassign(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        Ticket ticket = lockAccessible(tenantId, projectId, ticketId, user);
        ticket.unassign(user).ifPresent(changes::save);
        return tickets.saveAndFlush(ticket).toDto();
    }

    @Transactional
    public TicketDto setDueDate(UUID tenantId, UUID projectId, UUID ticketId, LocalDate dueDate, User user) {
        return changeDueDate(tenantId, projectId, ticketId, dueDate, user);
    }

    @Transactional
    public TicketDto clearDueDate(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        return changeDueDate(tenantId, projectId, ticketId, null, user);
    }

    @Transactional(readOnly = true)
    public PageDto<TicketChangeDto> history(
        UUID tenantId,
        UUID projectId,
        UUID ticketId,
        PageQuery page,
        User user
    ) {
        projectService.requireAccess(tenantId, projectId, user);
        if (!tickets.existsByIdAndProjectId(ticketId, projectId)) {
            throw new TicketNotFoundException();
        }
        return PageDto.of(changes.findByTicketId(ticketId, page.toPageable(NEWEST_FIRST))
            .map(TicketChange::toDto));
    }

    @Transactional
    public void delete(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        access.require(tenantId, user, TenantPermission.DELETE_TICKETS);
        tickets.delete(lockAccessible(tenantId, projectId, ticketId, user));
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Ticket deleted: userId={} tenantId={} projectId={} ticketId={}",
            userId, tenantId, projectId, ticketId));
    }

    private TicketDto changeDueDate(UUID tenantId, UUID projectId, UUID ticketId, LocalDate dueDate, User user) {
        Ticket ticket = lockAccessible(tenantId, projectId, ticketId, user);
        ticket.changeDueDate(dueDate, user).ifPresent(changes::save);
        return tickets.saveAndFlush(ticket).toDto();
    }

    private Ticket lockAccessible(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        return lockInProject(projectId, ticketId);
    }

    private Ticket lockInProject(UUID projectId, UUID ticketId) {
        return tickets.pessimisticWriteLockByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
    }
}
