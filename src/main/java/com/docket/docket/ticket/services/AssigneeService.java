package com.docket.docket.ticket.services;

import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.ticket.exceptions.AssigneeWithoutAccessException;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AssigneeService {

    private static final Sort BY_EMAIL = Sort.by("email");

    private final AssigneeRepository assignees;
    private final ProjectService projectService;

    @Transactional(readOnly = true)
    public PageDto<UserSummaryDto> list(UUID tenantId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        return PageDto.of(assignees
            .findAssignable(projectId, AssigneeRepository.ALL_PROJECTS_ROLES, page.toPageable(BY_EMAIL))
            .map(User::toSummaryDto));
    }

    @Transactional(readOnly = true)
    public User requireAssignable(UUID projectId, UUID userId) {
        return assignees.findAssignableById(projectId, userId, AssigneeRepository.ALL_PROJECTS_ROLES)
            .orElseThrow(AssigneeWithoutAccessException::new);
    }

    @Transactional(readOnly = true)
    public boolean isAssignable(UUID projectId, UUID userId) {
        return assignees.findAssignableById(projectId, userId, AssigneeRepository.ALL_PROJECTS_ROLES).isPresent();
    }
}
