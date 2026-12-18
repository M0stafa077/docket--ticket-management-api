package com.docket.docket.tenant.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.tenant.entities.TenantMembership;

public interface TenantMembershipRepository extends JpaRepository<TenantMembership, UUID> {

    @EntityGraph(attributePaths = "tenant")
    List<TenantMembership> findByUserId(UUID userId);

    @EntityGraph(attributePaths = "tenant")
    Optional<TenantMembership> findByTenantIdAndUserId(UUID tenantId, UUID userId);
}
