package com.docket.docket.project.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.project.entities.Project;

import jakarta.persistence.LockModeType;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    String HAS_ACCESS = """
        (exists (select 1 from ProjectMember pm where pm.project = p and pm.user = u)
        or exists (select 1 from ProjectGroup pg, GroupMember gm
            where pg.project = p and gm.group = pg.group and gm.user = u))
        """;

    Page<Project> findByTenantId(UUID tenantId, Pageable pageable);

    Optional<Project> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByIdAndTenantId(UUID id, UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id and p.tenant.id = :tenantId")
    Optional<Project> pessimisticWriteLockByIdAndTenantId(@Param("id") UUID id, @Param("tenantId") UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select p from Project p where p.id = :id and p.tenant.id = :tenantId")
    Optional<Project> pessimisticReadLockByIdAndTenantId(@Param("id") UUID id, @Param("tenantId") UUID tenantId);

    @Query(
        value = "select p from Project p join User u on u.id = :userId where p.tenant.id = :tenantId and "
            + HAS_ACCESS,
        countQuery = "select count(p) from Project p join User u on u.id = :userId where p.tenant.id = :tenantId and "
            + HAS_ACCESS
    )
    Page<Project> findVisibleTo(@Param("tenantId") UUID tenantId, @Param("userId") UUID userId, Pageable pageable);

    @Query("select count(p) > 0 from Project p join User u on u.id = :userId"
        + " where p.id = :projectId and p.tenant.id = :tenantId and " + HAS_ACCESS)
    boolean hasAccess(
        @Param("tenantId") UUID tenantId,
        @Param("projectId") UUID projectId,
        @Param("userId") UUID userId
    );
}
