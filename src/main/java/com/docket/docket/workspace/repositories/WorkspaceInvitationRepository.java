package com.docket.docket.workspace.repositories;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.workspace.entities.WorkspaceInvitation;
import com.docket.docket.workspace.enums.InvitationStatus;

import jakarta.persistence.LockModeType;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitation, UUID> {

    boolean existsByWorkspaceIdAndEmailAndStatusAndExpiresAtAfter(
        UUID workspaceId, String email, InvitationStatus status, Instant now);

    @EntityGraph(attributePaths = "workspace")
    Page<WorkspaceInvitation> findByWorkspaceIdAndStatusAndExpiresAtAfter(
        UUID workspaceId, InvitationStatus status, Instant now, Pageable pageable);

    @EntityGraph(attributePaths = "workspace")
    Page<WorkspaceInvitation> findByEmailAndStatusAndExpiresAtAfter(
        String email, InvitationStatus status, Instant now, Pageable pageable);

    Optional<WorkspaceInvitation> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from WorkspaceInvitation i join fetch i.workspace where i.id = :id")
    Optional<WorkspaceInvitation> pessimisticWriteLockById(@Param("id") UUID id);
}
