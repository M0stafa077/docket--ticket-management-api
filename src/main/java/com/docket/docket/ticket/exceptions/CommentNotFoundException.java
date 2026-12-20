package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class CommentNotFoundException extends NotFoundException {

    public CommentNotFoundException() {
        super("comment_not_found", "Comment not found");
    }
}
