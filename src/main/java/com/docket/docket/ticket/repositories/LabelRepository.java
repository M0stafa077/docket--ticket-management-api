package com.docket.docket.ticket.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.ticket.entities.Label;

import jakarta.persistence.LockModeType;

public interface LabelRepository extends JpaRepository<Label, UUID> {

    String USABLE_IN_PROJECT = "(l.project.id = :projectId or l.project is null)";

    @Query("select l from Label l where " + USABLE_IN_PROJECT)
    List<Label> findUsableIn(@Param("projectId") UUID projectId, Sort sort);

    long countByProjectId(UUID projectId);

    @Query("select count(l) > 0 from Label l where l.id = :id and " + USABLE_IN_PROJECT)
    boolean existsUsableIn(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Query("select count(l) > 0 from Label l where " + USABLE_IN_PROJECT + " and lower(l.name) = lower(:name)")
    boolean existsNameIn(@Param("projectId") UUID projectId, @Param("name") String name);

    @Query("select count(l) > 0 from Label l where " + USABLE_IN_PROJECT
        + " and lower(l.name) = lower(:name) and lower(l.name) <> lower(:currentName)")
    boolean existsOtherNameIn(
        @Param("projectId") UUID projectId,
        @Param("name") String name,
        @Param("currentName") String currentName
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Label l where l.id = :id and " + USABLE_IN_PROJECT)
    Optional<Label> pessimisticWriteLockUsableIn(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select l from Label l where l.id = :id and " + USABLE_IN_PROJECT)
    Optional<Label> pessimisticReadLockUsableIn(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Modifying
    @Query(nativeQuery = true, value = """
        insert into labels (id, created_at, updated_at, project_id, name)
        select gen_random_uuid(), now(), now(), :targetId, s.name
        from labels s
        where s.project_id = :sourceId
          and not exists (
            select 1 from labels t
            where (t.project_id = :targetId or t.project_id is null)
              and lower(t.name) = lower(s.name))
        """)
    int copyProjectLabels(@Param("sourceId") UUID sourceId, @Param("targetId") UUID targetId);

    @Modifying
    @Query(nativeQuery = true, value = """
        insert into ticket_labels (ticket_id, label_id) values (:ticketId, :labelId)
        on conflict do nothing
        """)
    void addToTicket(@Param("ticketId") UUID ticketId, @Param("labelId") UUID labelId);

    @Modifying
    @Query(nativeQuery = true, value = "delete from ticket_labels where ticket_id = :ticketId and label_id = :labelId")
    void removeFromTicket(@Param("ticketId") UUID ticketId, @Param("labelId") UUID labelId);
}
