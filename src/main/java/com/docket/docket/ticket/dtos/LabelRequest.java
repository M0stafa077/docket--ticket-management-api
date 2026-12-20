package com.docket.docket.ticket.dtos;

import com.docket.docket.ticket.entities.Label;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LabelRequest(
    @NotNull
    @Size(max = Label.NAME_MAX_LENGTH)
    @Pattern(regexp = TicketRules.TITLE_FORMAT, message = TicketRules.TITLE_MESSAGE)
    String name
) {
}
