package com.docket.docket.project.services;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.docket.docket.project.repositories.ProjectMemberRepository;
import com.docket.docket.workspace.events.WorkspaceMemberRemovedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProjectMembershipCleanup {

    private final ProjectMemberRepository projectMembers;

    @EventListener
    void on(WorkspaceMemberRemovedEvent event) {
        projectMembers.deleteAllInWorkspace(event.workspaceId(), event.userId());
    }
}
