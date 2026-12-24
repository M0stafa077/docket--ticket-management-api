package com.docket.docket.tenant.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.tenant.entities.TenantMembership;

public interface TenantMembershipRepository extends JpaRepository<TenantMembership, UUID> {

    @EntityGraph(attributePaths = "tenant")
    Page<TenantMembership> findByUserId(UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<TenantMembership> findByTenantId(UUID tenantId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<TenantMembership> findByTenantIdAndUserIdIn(UUID tenantId, Collection<UUID> userIds);

    @EntityGraph(attributePaths = "tenant")
    Optional<TenantMembership> findByTenantIdAndUserId(UUID tenantId, UUID userId);

    boolean existsByTenantIdAndUserEmail(UUID tenantId, String email);
}
