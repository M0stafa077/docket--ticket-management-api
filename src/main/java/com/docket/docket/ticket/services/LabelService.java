package com.docket.docket.ticket.services;

import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.common.api.AddedDto;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.entities.Label;
import com.docket.docket.ticket.exceptions.LabelNameTakenException;
import com.docket.docket.ticket.exceptions.LabelNotFoundException;
import com.docket.docket.ticket.exceptions.SystemLabelReadOnlyException;
import com.docket.docket.ticket.exceptions.TicketNotFoundException;
import com.docket.docket.ticket.repositories.LabelRepository;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabelService {

    private static final Sort BY_NAME = Sort.by("name");

    private final LabelRepository labels;
    private final TicketRepository tickets;
    private final ProjectService projectService;
    private final TenantAccess access;

    @Transactional(readOnly = true)
    public PageDto<LabelDto> list(UUID tenantId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        return PageDto.of(labels.findUsableIn(projectId, page.toPageable(BY_NAME)).map(Label::toDto));
    }

    @Transactional
    public LabelDto create(UUID tenantId, UUID projectId, String name, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        Project project = projectService.lockInTenant(tenantId, projectId);
        if (labels.existsNameIn(projectId, name)) {
            throw new LabelNameTakenException();
        }
        return labels.saveAndFlush(Label.of(project, name)).toDto();
    }

    @Transactional
    public LabelDto rename(UUID tenantId, UUID projectId, UUID labelId, String name, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_LABELS);
        projectService.requireAccess(tenantId, projectId, user);
        projectService.lockInTenant(tenantId, projectId);
        Label label = lockProjectLabel(projectId, labelId);
        if (labels.existsOtherNameIn(projectId, name, label.getName())) {
            throw new LabelNameTakenException();
        }
        label.rename(name);
        return labels.saveAndFlush(label).toDto();
    }

    @Transactional
    public void delete(UUID tenantId, UUID projectId, UUID labelId, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_LABELS);
        projectService.requireAccess(tenantId, projectId, user);
        labels.delete(lockProjectLabel(projectId, labelId));
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Label deleted: userId={} tenantId={} projectId={} labelId={}",
            userId, tenantId, projectId, labelId));
    }

    @Transactional
    public AddedDto importFrom(UUID tenantId, UUID projectId, UUID sourceProjectId, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_LABELS);
        projectService.requireAccess(tenantId, projectId, user);
        projectService.findInTenant(tenantId, sourceProjectId);
        projectService.lockInTenant(tenantId, projectId);
        return new AddedDto(labels.copyProjectLabels(sourceProjectId, projectId));
    }

    @Transactional
    public void addToTicket(UUID tenantId, UUID projectId, UUID ticketId, UUID labelId, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        tickets.pessimisticReadLockByIdAndProjectId(ticketId, projectId).orElseThrow(TicketNotFoundException::new);
        labels.pessimisticReadLockUsableIn(labelId, projectId).orElseThrow(LabelNotFoundException::new);
        labels.addToTicket(ticketId, labelId);
    }

    @Transactional
    public void removeFromTicket(UUID tenantId, UUID projectId, UUID ticketId, UUID labelId, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        if (!tickets.existsByIdAndProjectId(ticketId, projectId)) {
            throw new TicketNotFoundException();
        }
        if (!labels.existsUsableIn(labelId, projectId)) {
            throw new LabelNotFoundException();
        }
        labels.removeFromTicket(ticketId, labelId);
    }

    private Label lockProjectLabel(UUID projectId, UUID labelId) {
        Label label = labels.pessimisticWriteLockUsableIn(labelId, projectId).orElseThrow(LabelNotFoundException::new);
        if (label.isSystem()) {
            throw new SystemLabelReadOnlyException();
        }
        return label;
    }
}
