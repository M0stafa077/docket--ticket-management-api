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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Group g where g.id = :id and g.workspace.id = :workspaceId")
    Optional<Group> pessimisticWriteLockByIdAndWorkspaceId(
        @Param("id") UUID id,
        @Param("workspaceId") UUID workspaceId
    );
}
