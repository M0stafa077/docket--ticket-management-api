package com.docket.docket.project.services;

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
import com.docket.docket.project.dtos.ProjectRequest;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.entities.ProjectMember;
import com.docket.docket.project.exceptions.ProjectNotFoundException;
import com.docket.docket.project.exceptions.ProjectSlugTakenException;
import com.docket.docket.project.exceptions.SlugRequiredException;
import com.docket.docket.project.repositories.ProjectMemberRepository;
import com.docket.docket.project.repositories.ProjectRepository;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.tenant.services.TenantLock;
import com.docket.docket.tenant.services.TenantService;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final Sort BY_NAME = Sort.by("name");

    private final ProjectRepository projects;
    private final ProjectMemberRepository projectMembers;
    private final TenantAccess access;
    private final TenantLock tenantLock;
    private final TenantService tenantService;

    @Transactional
    public ProjectDto create(UUID tenantId, ProjectRequest request, User user) {
        TenantMembership membership = access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        String slug = request.slug() != null ? request.slug() : derivedSlug(request.name());
        Project project = saveUnique(Project.of(membership.getTenant(), request.name(), slug, user));
        projectMembers.save(ProjectMember.of(project, user, user));
        return project.toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<ProjectDto> list(UUID tenantId, PageQuery page, User user) {
        TenantMembership membership = access.membershipOf(tenantId, user);
        Pageable pageable = page.toPageable(BY_NAME);
        Page<Project> found = membership.getRole().can(TenantPermission.VIEW_ALL_PROJECTS)
            ? projects.findByTenantId(tenantId, pageable)
            : projects.findVisibleTo(tenantId, user.getId(), pageable);
        return PageDto.of(found.map(Project::toDto));
    }

    @Transactional(readOnly = true)
    public PageDto<ProjectDto> listForAdmin(UUID tenantId, PageQuery page) {
        tenantService.requireExists(tenantId);
        return PageDto.of(projects.findByTenantId(tenantId, page.toPageable(BY_NAME)).map(Project::toDto));
    }

    @Transactional(readOnly = true)
    public ProjectDto get(UUID tenantId, UUID projectId, User user) {
        requireAccess(tenantId, projectId, user);
        return findInTenant(tenantId, projectId).toDto();
    }

    @Transactional
    public ProjectDto update(UUID tenantId, UUID projectId, ProjectRequest request, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        Project project = findInTenant(tenantId, projectId);
        String slug = request.slug() != null ? request.slug() : project.getSlug();
        project.update(request.name(), slug);
        return saveUnique(project).toDto();
    }

    @Transactional
    public void delete(UUID tenantId, UUID projectId, User user) {
        tenantLock.pessimisticRead(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        projects.delete(findInTenant(tenantId, projectId));
        UUID userId = user.getId();
        AfterCommit.run(() -> log.info(
            "Project deleted: userId={} tenantId={} projectId={}", userId, tenantId, projectId));
    }

    @Transactional(readOnly = true)
    public void requireAccess(UUID tenantId, UUID projectId, User user) {
        TenantMembership membership = access.membershipOf(tenantId, user);
        boolean accessible = membership.getRole().can(TenantPermission.VIEW_ALL_PROJECTS)
            ? projects.existsByIdAndTenantId(projectId, tenantId)
            : projects.hasAccess(tenantId, projectId, user.getId());
        if (!accessible) {
            throw new ProjectNotFoundException();
        }
    }

    @Transactional(readOnly = true)
    public Project findInTenant(UUID tenantId, UUID projectId) {
        return projects.findByIdAndTenantId(projectId, tenantId).orElseThrow(ProjectNotFoundException::new);
    }

    @Transactional
    public Project lockInTenant(UUID tenantId, UUID projectId) {
        return projects.pessimisticWriteLockByIdAndTenantId(projectId, tenantId).orElseThrow(ProjectNotFoundException::new);
    }

    @Transactional
    public Project lockSharedInTenant(UUID tenantId, UUID projectId) {
        return projects.pessimisticReadLockByIdAndTenantId(projectId, tenantId).orElseThrow(ProjectNotFoundException::new);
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
