package com.docket.docket.group.services;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.docket.docket.group.repositories.GroupMemberRepository;
import com.docket.docket.workspace.events.WorkspaceMemberRemovedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GroupMembershipCleanup {

    private final GroupMemberRepository groupMembers;

    @EventListener
    void on(WorkspaceMemberRemovedEvent event) {
        groupMembers.deleteAllInWorkspace(event.workspaceId(), event.userId());
    }
}
