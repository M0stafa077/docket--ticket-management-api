package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class CommentDeletedException extends BusinessRuleException {

    public CommentDeletedException() {
        super("comment_deleted", "Comment was deleted");
    }
}
