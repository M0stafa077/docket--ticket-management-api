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
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.events.AccessReducedEvent;
import com.docket.docket.workspace.services.WorkspaceAccess;
import com.docket.docket.workspace.services.WorkspaceLock;
import com.docket.docket.workspace.services.WorkspaceMemberService;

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
    private final WorkspaceAccess access;
    private final WorkspaceLock workspaceLock;
    private final WorkspaceMemberService workspaceMembers;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageDto<ProjectMemberDto> listMembers(UUID workspaceId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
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
    public AddedDto addMembers(UUID workspaceId, UUID projectId, List<UUID> userIds, User user) {
        workspaceLock.pessimisticRead(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        Project project = projectService.lockInWorkspace(workspaceId, projectId);
        List<User> users = workspaceMembers.requireMembers(workspaceId, userIds);
        Set<UUID> existing = projectMembers.findDirectUserIds(projectId, userIds);
        List<ProjectMember> added = users.stream()
            .filter(member -> !existing.contains(member.getId()))
            .map(member -> ProjectMember.of(project, member, user))
            .toList();
        projectMembers.saveAll(added);
        if (!added.isEmpty()) {
            events.publishEvent(
                new ProjectMembersAddedEvent(
                    workspaceId,
                    projectId,
                    user.getId(),
                    added.stream().map(member -> member.getUser().getId()).toList()
                )
            );
        }
        return new AddedDto(added.size());
    }

    @Transactional
    public void removeMember(UUID workspaceId, UUID projectId, UUID userId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        projectService.findInWorkspace(workspaceId, projectId);
        projectMembers.deleteByProjectIdAndUserId(projectId, userId);
        events.publishEvent(new AccessReducedEvent(workspaceId, user.getId()));
    }

    @Transactional(readOnly = true)
    public PageDto<GroupDto> listGroups(UUID workspaceId, UUID projectId, PageQuery page, User user) {
        projectService.requireAccess(workspaceId, projectId, user);
        return PageDto.of(projectGroups.findByProjectId(projectId, page.toPageable(BY_GROUP_NAME))
            .map(link -> link.getGroup().toDto()));
    }

    @Transactional
    public void linkGroup(UUID workspaceId, UUID projectId, UUID groupId, User user) {
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        Project project = projectService.lockInWorkspace(workspaceId, projectId);
        Group group = groupService.findInWorkspace(workspaceId, groupId);
        if (!projectGroups.existsByProjectIdAndGroupId(projectId, groupId)) {
            projectGroups.save(ProjectGroup.of(project, group, user));
        }
    }

    @Transactional
    public void unlinkGroup(UUID workspaceId, UUID projectId, UUID groupId, User user) {
        workspaceLock.pessimisticWrite(workspaceId);
        access.require(workspaceId, user, WorkspacePermission.MANAGE_PROJECTS);
        projectService.findInWorkspace(workspaceId, projectId);
        projectGroups.deleteByProjectIdAndGroupId(projectId, groupId);
        events.publishEvent(new AccessReducedEvent(workspaceId, user.getId()));
    }
}
