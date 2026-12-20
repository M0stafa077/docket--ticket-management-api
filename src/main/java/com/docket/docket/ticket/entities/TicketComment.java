package com.docket.docket.ticket.entities;

import java.time.Instant;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.ticket.dtos.CommentDto;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ticket_comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketComment extends BaseEntity {

    public static final int TEXT_MAX_LENGTH = 10_000;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TicketComment parent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(length = TEXT_MAX_LENGTH)
    private String text;

    private Instant editedAt;

    @Column(nullable = false)
    private boolean deleted;

    public static TicketComment of(Ticket ticket, TicketComment parent, User author, String text) {
        TicketComment comment = new TicketComment();
        comment.ticket = ticket;
        comment.parent = parent;
        comment.author = author;
        comment.text = text;
        return comment;
    }

    public boolean isWrittenBy(User user) {
        return author.getId().equals(user.getId());
    }

    public void edit(String newText) {
        if (newText.equals(text)) return;

        text = newText;
        editedAt = Instant.now();
    }

    public void markDeleted() {
        text = null;
        deleted = true;
    }

    public CommentDto toDto(long replyCount) {
        return new CommentDto(
            getId(),
            parent == null ? null : parent.getId(),
            deleted,
            deleted ? null : text,
            deleted ? null : author.toSummaryDto(),
            replyCount,
            getCreatedAt(),
            deleted ? null : editedAt
        );
    }
}
