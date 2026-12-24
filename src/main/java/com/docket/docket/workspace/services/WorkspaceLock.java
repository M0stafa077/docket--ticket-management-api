package com.docket.docket.workspace.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.workspace.exceptions.WorkspaceNotFoundException;
import com.docket.docket.workspace.repositories.WorkspaceRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkspaceLock {

    private final WorkspaceRepository workspaces;

    public void pessimisticWrite(UUID workspaceId) {
        workspaces.pessimisticWriteLockById(workspaceId).orElseThrow(WorkspaceNotFoundException::new);
    }

    public void pessimisticRead(UUID workspaceId) {
        workspaces.pessimisticReadLockById(workspaceId).orElseThrow(WorkspaceNotFoundException::new);
    }
}
