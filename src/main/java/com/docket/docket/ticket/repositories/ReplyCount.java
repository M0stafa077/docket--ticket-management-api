package com.docket.docket.ticket.repositories;

import java.util.UUID;

public record ReplyCount(UUID parentId, long count) {
}
