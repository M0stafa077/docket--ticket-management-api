package com.docket.docket.ticket.entities;

import java.util.Objects;
import java.util.Optional;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.ticket.dtos.TicketChangeDto;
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
        TicketChange change = new TicketChange();
        change.ticket = ticket;
        change.field = field;
        change.oldValue = Objects.toString(oldValue, null);
        change.newValue = Objects.toString(newValue, null);
        change.changedBy = changedBy;
        return Optional.of(change);
    }

    public TicketChangeDto toDto() {
        return new TicketChangeDto(
            getId(),
            field,
            oldValue,
            newValue,
            changedBy.toSummaryDto(),
            getCreatedAt()
        );
    }
}
