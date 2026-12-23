package com.docket.docket.ticket.dtos;

import java.util.UUID;

import com.docket.docket.ticket.entities.TicketComment;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
    @NotBlank
    @Size(max = TicketComment.TEXT_MAX_LENGTH)
    @Pattern(regexp = TicketRules.NO_NUL_FORMAT, message = TicketRules.NO_NUL_MESSAGE)
    String text,

    UUID parentId
) {

    @AssertTrue(message = TicketRules.MENTIONS_MESSAGE)
    boolean isTextMentionsWithinLimit() {
        return MentionTokens.isWithinUserLimit(text);
    }

    @AssertTrue(message = TicketRules.TICKET_MENTIONS_MESSAGE)
    boolean isTextTicketMentionsWithinLimit() {
        return MentionTokens.isWithinTicketLimit(text);
    }
}
