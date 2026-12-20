package com.docket.docket.ticket.dtos;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;

public record TicketFilter(
    String q,
    List<TicketStatus> status,
    List<TicketPriority> priority,
    List<UUID> assigneeId,
    Boolean unassigned,
    List<UUID> labelId
) {

    public TicketFilter {
        q = q == null || q.isBlank() ? null : q;
        unassigned = Boolean.TRUE.equals(unassigned);
        status = present(status);
        priority = present(priority);
        assigneeId = present(assigneeId);
        labelId = present(labelId);
    }

    private static <T> List<T> present(List<T> values) {
        return values == null ? List.of() : values.stream().filter(Objects::nonNull).toList();
    }
}
