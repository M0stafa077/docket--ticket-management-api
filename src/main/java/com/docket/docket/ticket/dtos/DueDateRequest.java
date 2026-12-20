package com.docket.docket.ticket.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record DueDateRequest(@NotNull LocalDate dueDate) {

    @AssertTrue(message = TicketRules.DUE_DATE_MESSAGE)
    boolean isDueDateInRange() {
        return TicketRules.isDueDateInRange(dueDate);
    }
}
