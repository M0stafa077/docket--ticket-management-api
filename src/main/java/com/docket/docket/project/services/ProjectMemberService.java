package com.docket.docket.project.services;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.AddedDto;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.group.dtos.GroupDto;
import com.docket.docket.group.entities.Group;
import com.docket.docket.group.services.GroupService;
import com.docket.docket.project.dtos.ProjectMemberDto;
import com.docket.docket.project.entities.Project;
import com.docket.docket.project.entities.ProjectGroup;
import com.docket.docket.project.entities.ProjectMember;
import com.docket.docket.project.events.ProjectMembersAddedEvent;
import com.docket.docket.project.repositories.ProjectGroupRepository;
import com.docket.docket.project.repositories.ProjectMemberRepository;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.events.AccessReducedEvent;
import com.docket.docket.tenant.services.TenantAccess;
import com.docket.docket.tenant.services.TenantLock;
import com.docket.docket.tenant.services.TenantMemberService;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectMemberService {

    private static final Sort BY_EMAIL = Sort.by("email");
    private static final Sort BY_GROUP_NAME = Sort.by("group.name");

    private final ProjectService projectService;
    private final ProjectMemberRepository projectMembers;
    private final ProjectGroupRepository projectGroups;
    private final GroupService groupService;
    private final TenantAccess access;
    private final TenantLock tenantLock;
    private final TenantMemberService tenantMembers;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageDto<ProjectMemberDto> listMembers(UUID tenantId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        Page<User> members = projectMembers.findEffectiveMembers(projectId, page.toPageable(BY_EMAIL));
        List<UUID> ids = members.map(User::getId).getContent();
        Set<UUID> direct = ids.isEmpty() ? Set.of() : projectMembers.findDirectUserIds(projectId, ids);
        return PageDto.of(members.map(member -> new ProjectMemberDto(
            member.getId(),
            member.getFirstName(),
            member.getLastName(),
            member.getEmail(),
            direct.contains(member.getId())
        )));
    }

    @Transactional
    public AddedDto addMembers(UUID tenantId, UUID projectId, List<UUID> userIds, User user) {
        tenantLock.pessimisticRead(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        Project project = projectService.lockInTenant(tenantId, projectId);
        List<User> users = tenantMembers.requireMembers(tenantId, userIds);
        Set<UUID> existing = projectMembers.findDirectUserIds(projectId, userIds);
        List<ProjectMember> added = users.stream()
            .filter(member -> !existing.contains(member.getId()))
            .map(member -> ProjectMember.of(project, member, user))
            .toList();
        projectMembers.saveAll(added);
        if (!added.isEmpty()) {
            events.publishEvent(
                new ProjectMembersAddedEvent(
                    tenantId,
                    projectId,
                    user.getId(),
                    added.stream().map(member -> member.getUser().getId()).toList()
                )
            );
        }
        return new AddedDto(added.size());
    }

    @Transactional
    public void removeMember(UUID tenantId, UUID projectId, UUID userId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        projectService.findInTenant(tenantId, projectId);
        projectMembers.deleteByProjectIdAndUserId(projectId, userId);
        events.publishEvent(new AccessReducedEvent(tenantId, user.getId()));
    }

    @Transactional(readOnly = true)
    public PageDto<GroupDto> listGroups(UUID tenantId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(tenantId, projectId, user);
        return PageDto.of(projectGroups.findByProjectId(projectId, page.toPageable(BY_GROUP_NAME))
            .map(link -> link.getGroup().toDto()));
    }

    @Transactional
    public void linkGroup(UUID tenantId, UUID projectId, UUID groupId, User user) {
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        Project project = projectService.lockInTenant(tenantId, projectId);
        Group group = groupService.findInTenant(tenantId, groupId);
        if (!projectGroups.existsByProjectIdAndGroupId(projectId, groupId)) {
            projectGroups.save(ProjectGroup.of(project, group, user));
        }
    }

    @Transactional
    public void unlinkGroup(UUID tenantId, UUID projectId, UUID groupId, User user) {
        tenantLock.pessimisticWrite(tenantId);
        access.require(tenantId, user, TenantPermission.MANAGE_PROJECTS);
        projectService.findInTenant(tenantId, projectId);
        projectGroups.deleteByProjectIdAndGroupId(projectId, groupId);
        events.publishEvent(new AccessReducedEvent(tenantId, user.getId()));
    }
}
