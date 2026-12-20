package com.docket.docket.ticket.entities;

import java.util.Objects;
import java.util.Optional;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.ticket.dtos.TicketChangeDto;
import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ticket_changes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketChange extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketField field;

    private String oldValue;

    private String newValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_assignee_id")
    private User oldAssignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_assignee_id")
    private User newAssignee;

    @Enumerated(EnumType.STRING)
    private TicketChangeReason reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    static Optional<TicketChange> between(
        Ticket ticket,
        TicketField field,
        Object oldValue,
        Object newValue,
        User changedBy
    ) {
        if (Objects.equals(oldValue, newValue)) {
            return Optional.empty();
        }
        TicketChange change = of(ticket, field, changedBy);
        change.oldValue = Objects.toString(oldValue, null);
        change.newValue = Objects.toString(newValue, null);
        return Optional.of(change);
    }

    static TicketChange ofAssignee(
        Ticket ticket,
        User oldAssignee,
        User newAssignee,
        TicketChangeReason reason,
        User changedBy
    ) {
        TicketChange change = of(ticket, TicketField.ASSIGNEE, changedBy);
        change.oldAssignee = oldAssignee;
        change.newAssignee = newAssignee;
        change.reason = reason;
        return change;
    }

    private static TicketChange of(Ticket ticket, TicketField field, User changedBy) {
        TicketChange change = new TicketChange();
        change.ticket = ticket;
        change.field = field;
        change.changedBy = changedBy;
        return change;
    }

    public TicketChangeDto toDto() {
        return new TicketChangeDto(
            getId(),
            field,
            oldValue,
            newValue,
            oldAssignee == null ? null : oldAssignee.toSummaryDto(),
            newAssignee == null ? null : newAssignee.toSummaryDto(),
            reason,
            changedBy.toSummaryDto(),
            getCreatedAt()
        );
    }
}
