package com.docket.docket.workspace.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.workspace.entities.WorkspaceMembership;

public interface WorkspaceMembershipRepository extends JpaRepository<WorkspaceMembership, UUID> {

    @EntityGraph(attributePaths = "workspace")
    Page<WorkspaceMembership> findByUserId(UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<WorkspaceMembership> findByWorkspaceId(UUID workspaceId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<WorkspaceMembership> findByWorkspaceIdAndUserIdIn(UUID workspaceId, Collection<UUID> userIds);

    @EntityGraph(attributePaths = "workspace")
    Optional<WorkspaceMembership> findByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);

    boolean existsByWorkspaceIdAndUserEmail(UUID workspaceId, String email);
}
