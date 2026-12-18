package com.docket.docket.tenant.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.tenant.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    @Query("select m.tenant from TenantMembership m where m.user.id = :userId")
    List<Tenant> findAllByMemberId(@Param("userId") UUID userId);
}
