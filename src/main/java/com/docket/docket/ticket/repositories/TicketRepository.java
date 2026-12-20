package com.docket.docket.ticket.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketStatus;

import jakarta.persistence.LockModeType;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    @EntityGraph(attributePaths = { "createdBy", "assignee" })
    Page<Ticket> findByProjectId(UUID projectId, Pageable pageable);

    @EntityGraph(attributePaths = { "createdBy", "assignee" })
    Optional<Ticket> findByIdAndProjectId(UUID id, UUID projectId);

    boolean existsByIdAndProjectId(UUID id, UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.id = :id and t.project.id = :projectId")
    Optional<Ticket> pessimisticWriteLockByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select t from Ticket t where t.id = :id and t.project.id = :projectId")
    Optional<Ticket> pessimisticReadLockByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t join t.project p join t.assignee u"
        + " where p.tenant.id = :tenantId and t.status in :statuses and not "
        + AssigneeRepository.CAN_BE_ASSIGNED
        + " order by t.id")
    List<Ticket> pessimisticWriteLockWithAssigneeWithoutAccess(
        @Param("tenantId") UUID tenantId,
        @Param("statuses") Collection<TicketStatus> statuses,
        @Param("allProjectsRoles") Collection<TenantRole> allProjectsRoles
    );
}
