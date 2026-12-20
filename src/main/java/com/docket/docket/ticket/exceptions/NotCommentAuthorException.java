package com.docket.docket.ticket.exceptions;

import com.docket.docket.common.exceptions.ForbiddenException;

public class NotCommentAuthorException extends ForbiddenException {

    public NotCommentAuthorException() {
        super("not_comment_author", "Only the comment's author can do this");
    }
}
