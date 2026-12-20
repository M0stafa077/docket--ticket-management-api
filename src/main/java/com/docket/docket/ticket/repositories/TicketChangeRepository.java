package com.docket.docket.ticket.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.ticket.entities.TicketChange;

public interface TicketChangeRepository extends JpaRepository<TicketChange, UUID> {

    @EntityGraph(attributePaths = { "changedBy", "oldAssignee", "newAssignee" })
    Page<TicketChange> findByTicketId(UUID ticketId, Pageable pageable);
}
