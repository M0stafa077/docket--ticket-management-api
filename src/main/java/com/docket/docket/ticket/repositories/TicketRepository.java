package com.docket.docket.ticket.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.ticket.dtos.SubIssueCountDto;
import com.docket.docket.ticket.dtos.TicketMentionDto;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.workspace.enums.WorkspaceRole;

import jakarta.persistence.LockModeType;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    @EntityGraph(attributePaths = { "createdBy", "assignee", "labels" })
    Optional<Ticket> findByIdAndProjectId(UUID id, UUID projectId);

    @EntityGraph(attributePaths = { "createdBy", "assignee", "labels" })
    Optional<Ticket> findByProjectIdAndNumber(UUID projectId, int number);

    @Query("select new com.docket.docket.ticket.repositories.TicketLabel(t.id, l)"
        + " from Ticket t join t.labels l where t.id in :ticketIds order by l.name, l.id")
    List<TicketLabel> findLabelsByTicketIds(@Param("ticketIds") Collection<UUID> ticketIds);

    boolean existsByIdAndProjectId(UUID id, UUID projectId);

    long countByProjectIdAndIdIn(UUID projectId, Collection<UUID> ids);

    @Query("select new com.docket.docket.ticket.dtos.TicketMentionDto("
        + "t.id, t.number, concat(p.key, '-', cast(t.number as string)), t.title, t.status)"
        + " from Ticket t join t.project p where p.id = :projectId and t.id in :ids")
    List<TicketMentionDto> findMentionsByIds(@Param("projectId") UUID projectId, @Param("ids") Collection<UUID> ids);

    @EntityGraph(attributePaths = { "createdBy", "assignee" })
    Page<Ticket> findByParentId(UUID parentId, Pageable pageable);

    @Query("select new com.docket.docket.ticket.repositories.SubIssueCount(t.parent.id, count(t),"
        + " sum(case when t.status in :open then 0 else 1 end))"
        + " from Ticket t where t.parent.id in :parentIds group by t.parent.id")
    List<SubIssueCount> countSubIssuesByParentIds(
        @Param("parentIds") Collection<UUID> parentIds,
        @Param("open") Collection<TicketStatus> open
    );

    default Map<UUID, SubIssueCountDto> subIssueCountsOf(Collection<UUID> parentIds) {
        if (parentIds.isEmpty()) return Map.of();

        return countSubIssuesByParentIds(parentIds, TicketStatus.OPEN).stream()
            .collect(Collectors.toMap(SubIssueCount::parentId, SubIssueCount::toDto));
    }

    @Query(nativeQuery = true, value = """
        with recursive chain (id, parent_id, depth) as (
            select id, parent_id, 1 from tickets where id = :ticketId
            union all
            select t.id, t.parent_id, c.depth + 1
            from tickets t join chain c on t.id = c.parent_id
            where c.depth < 64)
        select id from chain
        """)
    List<UUID> findAncestorIdsFrom(@Param("ticketId") UUID ticketId);

    @Query(nativeQuery = true, value = """
        with recursive tree (id, level) as (
            select id, 1 from tickets where id = :ticketId
            union all
            select t.id, tr.level + 1
            from tickets t join tree tr on t.parent_id = tr.id
            where tr.level < 64)
        select coalesce(max(level), 0) from tree
        """)
    int subtreeHeight(@Param("ticketId") UUID ticketId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.id = :id and t.project.id = :projectId")
    Optional<Ticket> pessimisticWriteLockByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select t from Ticket t where t.id = :id and t.project.id = :projectId")
    Optional<Ticket> pessimisticReadLockByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t join t.project p join t.assignee u"
        + " where p.workspace.id = :workspaceId and t.status in :statuses and not "
        + AssigneeRepository.CAN_BE_ASSIGNED
        + " order by t.id")
    List<Ticket> pessimisticWriteLockWithAssigneeWithoutAccess(
        @Param("workspaceId") UUID workspaceId,
        @Param("statuses") Collection<TicketStatus> statuses,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles
    );
}
