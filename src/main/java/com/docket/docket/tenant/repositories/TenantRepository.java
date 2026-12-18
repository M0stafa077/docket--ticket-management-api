package com.docket.docket.tenant.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.tenant.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, UUID> { }
