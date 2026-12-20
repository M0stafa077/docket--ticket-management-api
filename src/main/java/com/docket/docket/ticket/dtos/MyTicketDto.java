package com.docket.docket.ticket.dtos;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.user.dtos.UserSummaryDto;

public record MyTicketDto(
    UUID id,
    UUID projectId,
    String projectName,
    String projectSlug,
    int number,
    String key,
    String title,
    TicketStatus status,
    TicketPriority priority,
    LocalDate dueDate,
    UserSummaryDto assignee,
    UserSummaryDto createdBy,
    List<LabelDto> labels,
    UUID parentId,
    SubIssueCountDto subIssues,
    Instant createdAt,
    Instant updatedAt
) {
}
