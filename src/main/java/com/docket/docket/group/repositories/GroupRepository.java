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

    Page<Group> findByTenantId(UUID tenantId, Pageable pageable);

    Optional<Group> findByIdAndTenantId(UUID id, UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Group g where g.id = :id and g.tenant.id = :tenantId")
    Optional<Group> pessimisticWriteLockByIdAndTenantId(@Param("id") UUID id, @Param("tenantId") UUID tenantId);
}
