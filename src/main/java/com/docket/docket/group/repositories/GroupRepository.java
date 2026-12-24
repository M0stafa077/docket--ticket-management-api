package com.docket.docket.group.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.group.entities.Group;

import jakarta.persistence.LockModeType;

public interface GroupRepository extends JpaRepository<Group, UUID> {

    Page<Group> findByWorkspaceId(UUID workspaceId, Pageable pageable);

    Optional<Group> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    long countByWorkspaceId(UUID workspaceId);

    @Query("""
        select coalesce(max(sizes.groups), 0) from (
            select count(g) as groups from Group g
            where g.workspace.id in (
                select owned.workspace.id from WorkspaceMembership owned
                where owned.user.id = :ownerId and owned.role = OWNER)
            group by g.workspace.id
        ) sizes
        """)
    long countGroupsOfLargestOwnedBy(@Param("ownerId") UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Group g where g.id = :id and g.workspace.id = :workspaceId")
    Optional<Group> pessimisticWriteLockByIdAndWorkspaceId(
        @Param("id") UUID id,
        @Param("workspaceId") UUID workspaceId
    );
}
