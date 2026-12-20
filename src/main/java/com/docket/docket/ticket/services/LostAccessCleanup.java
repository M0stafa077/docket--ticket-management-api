package com.docket.docket.ticket.services;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.docket.docket.tenant.events.AccessReducedEvent;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.ticket.repositories.TicketChangeRepository;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LostAccessCleanup {

    private final TicketRepository tickets;
    private final TicketChangeRepository changes;
    private final UserRepository users;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void on(AccessReducedEvent event) {
        tickets.flush();
        List<Ticket> affected = tickets.pessimisticWriteLockWithAssigneeWithoutAccess(
            event.tenantId(), TicketStatus.OPEN, AssigneeRepository.ALL_PROJECTS_ROLES);
        User actor = users.getReferenceById(event.actorId());
        affected.forEach(ticket -> changes.save(ticket.unassignAfterAccessLoss(actor)));
    }
}
