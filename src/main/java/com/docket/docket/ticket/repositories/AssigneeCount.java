package com.docket.docket.ticket.repositories;

import java.util.UUID;

public record AssigneeCount(UUID assigneeId, long total) {
}
