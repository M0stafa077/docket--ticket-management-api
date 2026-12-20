package com.docket.docket.ticket.dtos;

import java.util.Locale;

import com.docket.docket.ticket.enums.TicketSectionType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TicketSectionQuery(
    @NotNull
    @Pattern(regexp = "status|priority|assignee", message = "must be status, priority or assignee")
    String by
) {

    public TicketSectionType type() {
        return TicketSectionType.valueOf(by.toUpperCase(Locale.ROOT));
    }
}
