package com.docket.docket.ticket.services;

import java.time.LocalDate;
import java.util.Objects;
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
import com.docket.docket.ticket.dtos.CreateTicketRequest;
import com.docket.docket.ticket.dtos.TicketChangeDto;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.dtos.TicketSummaryDto;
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
    private final TenantAccess access;

    @Transactional
    public TicketDto create(UUID tenantId, UUID projectId, CreateTicketRequest request, User user) {
        projectService.findAccessible(tenantId, projectId, user);
        Project project = projectService.lockSharedInTenant(tenantId, projectId);
        Ticket ticket = Ticket.of(
            project,
            request.title(),
            Objects.requireNonNullElse(request.body(), ""),
            Objects.requireNonNullElse(request.status(), TicketStatus.BACKLOG),
            Objects.requireNonNullElse(request.priority(), TicketPriority.NO_PRIORITY),
            request.dueDate(),
            user
        );
        return tickets.saveAndFlush(ticket).toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<TicketSummaryDto> list(UUID tenantId, UUID projectId, PageQuery page, User user) {
        projectService.findAccessible(tenantId, projectId, user);
        return PageDto.of(tickets.findByProjectId(projectId, page.toPageable(NEWEST_FIRST))
            .map(Ticket::toSummaryDto));
    }

    @Transactional(readOnly = true)
    public TicketDto get(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        return findAccessible(tenantId, projectId, ticketId, user).toDto();
    }

    @Transactional
    public TicketDto update(UUID tenantId, UUID projectId, UUID ticketId, UpdateTicketRequest request, User user) {
        Ticket ticket = lockAccessible(tenantId, projectId, ticketId, user);
        if (request.title() != null) {
            ticket.changeTitle(request.title());
        }
        if (request.body() != null) {
            ticket.changeBody(request.body());
        }
        if (request.status() != null) {
            ticket.changeStatus(request.status(), user).ifPresent(changes::save);
        }
        if (request.priority() != null) {
            ticket.changePriority(request.priority(), user).ifPresent(changes::save);
        }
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
        findAccessible(tenantId, projectId, ticketId, user);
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

    private Ticket findAccessible(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        projectService.findAccessible(tenantId, projectId, user);
        return tickets.findByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
    }

    private Ticket lockAccessible(UUID tenantId, UUID projectId, UUID ticketId, User user) {
        projectService.findAccessible(tenantId, projectId, user);
        return tickets.lockByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
    }
}
