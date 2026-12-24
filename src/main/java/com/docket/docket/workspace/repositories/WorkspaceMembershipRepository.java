package com.docket.docket.workspace.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.workspace.entities.WorkspaceMembership;
import com.docket.docket.workspace.enums.WorkspaceRole;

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

    boolean existsByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);

    long countByUserIdAndRole(UUID userId, WorkspaceRole role);

    long countByWorkspaceId(UUID workspaceId);

    @Query("select m.user.id from WorkspaceMembership m where m.workspace.id = :workspaceId and m.role = OWNER")
    Optional<UUID> findOwnerId(@Param("workspaceId") UUID workspaceId);

    @Query("""
        select coalesce(max(sizes.members), 0) from (
            select count(m) as members from WorkspaceMembership m
            where m.workspace.id in (
                select owned.workspace.id from WorkspaceMembership owned
                where owned.user.id = :ownerId and owned.role = OWNER)
            group by m.workspace.id
        ) sizes
        """)
    long countMembersOfLargestOwnedBy(@Param("ownerId") UUID ownerId);
}
