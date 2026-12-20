package com.docket.docket.ticket.repositories;

import java.util.UUID;

import com.docket.docket.user.entities.User;

public record CommentMention(UUID commentId, User user) {
}
