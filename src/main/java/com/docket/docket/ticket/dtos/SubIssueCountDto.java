package com.docket.docket.ticket.dtos;

public record SubIssueCountDto(long total, long finished) {

    public static final SubIssueCountDto NONE = new SubIssueCountDto(0, 0);
}
