package com.docket.docket.ticket.dtos;

import java.time.Instant;
import java.util.UUID;

import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;
import com.docket.docket.user.dtos.UserSummaryDto;

public record TicketChangeDto(
    UUID id,
    TicketField field,
    String oldValue,
    String newValue,
    UserSummaryDto oldAssignee,
    UserSummaryDto newAssignee,
    TicketChangeReason reason,
    UserSummaryDto changedBy,
    Instant changedAt
) {
}
