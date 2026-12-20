package com.docket.docket.ticket.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.ticket.entities.Ticket;

import jakarta.persistence.LockModeType;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    @EntityGraph(attributePaths = "createdBy")
    Page<Ticket> findByProjectId(UUID projectId, Pageable pageable);

    @EntityGraph(attributePaths = "createdBy")
    Optional<Ticket> findByIdAndProjectId(UUID id, UUID projectId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.id = :id and t.project.id = :projectId")
    Optional<Ticket> lockByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);
}
