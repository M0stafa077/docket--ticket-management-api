package com.docket.docket.ticket.services;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.ticket.audit.TicketAudit;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.user.entities.User;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class TicketEditor {

    @TicketAudit(field = TicketField.STATUS)
    public void changeStatus(Ticket ticket, TicketStatus status, User actor) {
        ticket.changeStatus(status);
    }

    @TicketAudit(field = TicketField.PRIORITY)
    public void changePriority(Ticket ticket, TicketPriority priority, User actor) {
        ticket.changePriority(priority);
    }

    @TicketAudit(field = TicketField.DUE_DATE)
    public void changeDueDate(Ticket ticket, LocalDate dueDate, User actor) {
        ticket.changeDueDate(dueDate);
    }

    @TicketAudit(field = TicketField.ASSIGNEE)
    public void assign(Ticket ticket, User assignee, User actor) {
        ticket.assignTo(assignee);
    }

    @TicketAudit(field = TicketField.ASSIGNEE)
    public void unassign(Ticket ticket, User actor) {
        ticket.unassign();
    }

    @TicketAudit(field = TicketField.ASSIGNEE, reason = TicketChangeReason.ACCESS_LOST)
    public void unassignAfterAccessLoss(Ticket ticket, User actor) {
        ticket.unassign();
    }
}
