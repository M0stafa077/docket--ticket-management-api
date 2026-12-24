package com.docket.docket.tenant.repositories;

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

import com.docket.docket.tenant.entities.TenantInvitation;
import com.docket.docket.tenant.enums.InvitationStatus;

import jakarta.persistence.LockModeType;

public interface TenantInvitationRepository extends JpaRepository<TenantInvitation, UUID> {

    boolean existsByTenantIdAndEmailAndStatusAndExpiresAtAfter(
        UUID tenantId, String email, InvitationStatus status, Instant now);

    @EntityGraph(attributePaths = "tenant")
    Page<TenantInvitation> findByTenantIdAndStatusAndExpiresAtAfter(
        UUID tenantId, InvitationStatus status, Instant now, Pageable pageable);

    @EntityGraph(attributePaths = "tenant")
    Page<TenantInvitation> findByEmailAndStatusAndExpiresAtAfter(
        String email, InvitationStatus status, Instant now, Pageable pageable);

    Optional<TenantInvitation> findByIdAndTenantId(UUID id, UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from TenantInvitation i join fetch i.tenant where i.id = :id")
    Optional<TenantInvitation> pessimisticWriteLockById(@Param("id") UUID id);
}
