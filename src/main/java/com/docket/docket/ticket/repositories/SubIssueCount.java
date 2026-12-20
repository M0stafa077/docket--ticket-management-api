package com.docket.docket.ticket.repositories;

import java.util.UUID;

import com.docket.docket.ticket.dtos.SubIssueCountDto;

public record SubIssueCount(UUID parentId, long total, long finished) {

    public SubIssueCountDto toDto() {
        return new SubIssueCountDto(total, finished);
    }
}
