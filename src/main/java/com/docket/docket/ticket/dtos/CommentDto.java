package com.docket.docket.ticket.dtos;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.docket.docket.user.dtos.UserSummaryDto;

public record CommentDto(
    UUID id,
    UUID parentId,
    boolean deleted,
    String text,
    List<UserSummaryDto> mentions,
    List<TicketMentionDto> ticketMentions,
    UserSummaryDto author,
    long replyCount,
    Instant createdAt,
    Instant editedAt
) {
}
