package com.docket.docket.tenant.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.docket.docket.tenant.exceptions.TenantNotFoundException;
import com.docket.docket.tenant.repositories.TenantRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TenantLock {

    private final TenantRepository tenants;

    public void pessimisticWrite(UUID tenantId) {
        tenants.pessimisticWriteLockById(tenantId).orElseThrow(TenantNotFoundException::new);
    }

    public void pessimisticRead(UUID tenantId) {
        tenants.pessimisticReadLockById(tenantId).orElseThrow(TenantNotFoundException::new);
    }
}
