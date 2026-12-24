package com.docket.docket.project.services;

import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.AfterCommit;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.dtos.ProjectDto;
import com.docket.docket.project.dtos.ProjectKeyDto;
import com.docket.docket.project.dtos.ProjectRequest;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.entities.ProjectMember;
import com.docket.docket.project.exceptions.ProjectKeyRequiredException;
import com.docket.docket.project.exceptions.ProjectKeyTakenException;
import com.docket.docket.project.exceptions.ProjectNotFoundException;
import com.docket.docket.project.exceptions.ProjectSlugTakenException;
import com.docket.docket.project.exceptions.SlugRequiredException;
import com.docket.docket.project.repositories.ProjectMemberRepository;
import com.docket.docket.project.repositories.ProjectRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.services.WorkspaceAccess;
import com.docket.docket.workspace.services.WorkspaceLock;
import com.docket.docket.workspace.services.WorkspaceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final Sort BY_NAME = Sort.by("name");

    private final ProjectRepository projects;
    private final ProjectMemberRepository projectMembers;
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final WorkspaceService workspaceService;

    @Transactional
    public ProjectDto create(UUID workspaceId, ProjectRequest request, User user) {
        WorkspaceMembership membership = access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        String slug = request.slug() != null ? request.slug() : derivedSlug(request.name());
        String key = request.normalizedKey();
        if (key == null) {
            key = availableKey(workspaceId, request.name());
        } else if (projects.isKeyTaken(workspaceId, key)) {
            throw new ProjectKeyTakenException();
        }
        Project project = saveUnique(Project.of(membership.getWorkspace(), request.name(), slug, key, user));
        insertCurrentKey(workspaceId, key, project.getId());
        projectMembers.save(ProjectMember.of(project, user, user));
        return project.toDto();
    }

    @Transactional(readOnly = true)
    public ProjectKeyDto suggestKey(UUID workspaceId, String name, User user) {
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        return new ProjectKeyDto(availableKey(workspaceId, name));
    }

    @Transactional(readOnly = true)
    public PageDto<ProjectDto> list(UUID workspaceId, PageQuery page, User user) {
        WorkspaceMembership membership = access.membershipOf(workspaceId, user);
        Pageable pageable = page.toPageable(BY_NAME);
        Page<Project> found = membership.getRole().can(WorkspacePermission.VIEW_ALL_PROJECTS)
            ? projects.findByWorkspaceId(workspaceId, pageable)
            : projects.findVisibleTo(workspaceId, user.getId(), pageable);
        return PageDto.of(found.map(Project::toDto));
    }

    @Transactional(readOnly = true)
    public PageDto<ProjectDto> listForAdmin(UUID workspaceId, PageQuery page) {
        workspaceService.requireExists(workspaceId);
        return PageDto.of(projects.findByWorkspaceId(workspaceId, page.toPageable(BY_NAME)).map(Project::toDto));
    }

    @Transactional(readOnly = true)
    public ProjectDto get(UUID workspaceId, UUID projectId, User user) {
        requireAccess(workspaceId, projectId, user);
        return findInWorkspace(workspaceId, projectId).toDto();
    }

    @Transactional
    public ProjectDto update(UUID workspaceId, UUID projectId, ProjectRequest request, User user) {
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        Project project = lockInWorkspace(workspaceId, projectId);
        String slug = request.slug() != null ? request.slug() : project.getSlug();
        project.update(request.name(), slug);
        saveUnique(project);
        String key = request.normalizedKey();
        if (key != null && !key.equals(project.getKey())) {
            changeKey(project, key);
            projects.saveAndFlush(project);
        }
        return project.toDto();
    }

    @Transactional
    public void delete(UUID workspaceId, UUID projectId, User user) {
        workspaceLock.pessimisticRead(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        projects.delete(findInWorkspace(workspaceId, projectId));
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Project deleted: userId={} workspaceId={} projectId={}", userId, workspaceId, projectId));
    }

    @Transactional(readOnly = true)
    public void requireAccess(UUID workspaceId, UUID projectId, User user) {
        if (!hasAccess(workspaceId, projectId, user)) {
            throw new ProjectNotFoundException();
        }
    }

    @Transactional(readOnly = true)
    public boolean hasAccess(UUID workspaceId, UUID projectId, User user) {
        WorkspaceMembership membership = access.membershipOf(workspaceId, user);
        return membership.getRole().can(WorkspacePermission.VIEW_ALL_PROJECTS)
            ? projects.existsByIdAndWorkspaceId(projectId, workspaceId)
            : projects.hasAccess(workspaceId, projectId, user.getId());
    }

    @Transactional(readOnly = true)
    public Optional<UUID> findIdByKey(UUID workspaceId, String key) {
        return projects.findIdByKey(workspaceId, key);
    }

    @Transactional
    public int takeTicketNumber(UUID workspaceId, UUID projectId) {
        return projects.incrementTicketCounter(workspaceId, projectId).orElseThrow(ProjectNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public Project findInWorkspace(UUID workspaceId, UUID projectId) {
        return projects.findByIdAndWorkspaceId(projectId, workspaceId).orElseThrow(ProjectNotFoundException::new);
    }

    @Transactional
    public Project lockInWorkspace(UUID workspaceId, UUID projectId) {
        return projects.pessimisticWriteLockByIdAndWorkspaceId(projectId, workspaceId)
            .orElseThrow(ProjectNotFoundException::new);
    }

    private String availableKey(UUID workspaceId, String name) {
        String base = ProjectKeys.fromName(name);
        if (base.isEmpty()) {
            throw new ProjectKeyRequiredException();
        }
        return ProjectKeys.firstFree(base, candidate -> projects.isKeyTaken(workspaceId, candidate));
    }

    private void changeKey(Project project, String key) {
        UUID workspaceId = project.getWorkspace().getId();
        if (projects.isKeyTakenByOtherProject(workspaceId, key, project.getId())) {
            throw new ProjectKeyTakenException();
        }
        projects.clearCurrentKey(project.getId());
        if (projects.restoreOldKey(project.getId(), key) == 0) {
            insertCurrentKey(workspaceId, key, project.getId());
        }
        project.changeKey(key);
    }

    private void insertCurrentKey(UUID workspaceId, String key, UUID projectId) {
        try {
            projects.insertCurrentKey(workspaceId, key, projectId);
        } catch (DataIntegrityViolationException e) {
            throw new ProjectKeyTakenException();
        }
    }

    private static String derivedSlug(String name) {
        String slug = Slugs.fromName(name);
        if (slug.isEmpty()) {
            throw new SlugRequiredException();
        }
        return slug;
    }

    private Project saveUnique(Project project) {
        try {
            return projects.saveAndFlush(project);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintKind.UNIQUE) {
                throw new ProjectSlugTakenException();
            }
            throw e;
        }
    }
}
