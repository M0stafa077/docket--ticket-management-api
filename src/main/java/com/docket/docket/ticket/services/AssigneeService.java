package com.docket.docket.ticket.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.ticket.exceptions.AssigneeWithoutAccessException;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.ticket.repositories.LikePattern;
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
    public PageDto<UserSummaryDto> list(UUID workspaceId, UUID projectId, String q, PageQuery page, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        Pageable pageable = page.toPageable(BY_EMAIL);
        Page<User> found = q == null || q.isBlank()
            ? assignees.findAssignable(projectId, AssigneeRepository.ALL_PROJECTS_ROLES, pageable)
            : assignees.findAssignableMatching(
                projectId, LikePattern.containing(q), AssigneeRepository.ALL_PROJECTS_ROLES, pageable);
        return PageDto.of(found.map(User::toSummaryDto));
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
