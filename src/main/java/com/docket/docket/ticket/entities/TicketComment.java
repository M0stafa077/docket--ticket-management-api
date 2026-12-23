package com.docket.docket.ticket.entities;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.ticket.dtos.CommentDto;
import com.docket.docket.ticket.dtos.TicketMentionDto;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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

    @ManyToMany
    @JoinTable(
        name = "comment_mentions",
        joinColumns = @JoinColumn(name = "comment_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Getter(AccessLevel.NONE)
    private Set<User> mentions = new LinkedHashSet<>();

    public static TicketComment of(
        Ticket ticket,
        TicketComment parent,
        User author,
        String text,
        Set<User> mentionedUsers
    ) {
        TicketComment comment = new TicketComment();
        comment.ticket = ticket;
        comment.parent = parent;
        comment.author = author;
        comment.text = text;
        comment.mentions.addAll(mentionedUsers);
        return comment;
    }

    public boolean isWrittenBy(User user) {
        return author.getId().equals(user.getId());
    }

    public boolean hasText(String candidate) {
        return candidate.equals(text);
    }

    public Set<User> mentionedUsers() {
        return new LinkedHashSet<>(mentions);
    }

    public void edit(String newText, Set<User> mentionedUsers) {
        if (hasText(newText)) return;

        text = newText;
        editedAt = Instant.now();
        MentionedUsers.replace(mentions, mentionedUsers);
    }

    public void markDeleted() {
        text = null;
        deleted = true;
        mentions.clear();
    }

    public CommentDto toDto(long replyCount, List<TicketMentionDto> ticketMentions) {
        return toDto(replyCount, MentionedUsers.byEmail(mentions), ticketMentions);
    }

    public CommentDto toDto(
        long replyCount,
        List<UserSummaryDto> mentionDtos,
        List<TicketMentionDto> ticketMentions
    ) {
        return new CommentDto(
            getId(),
            parent == null ? null : parent.getId(),
            deleted,
            deleted ? null : text,
            deleted ? List.of() : mentionDtos,
            deleted ? List.of() : ticketMentions,
            deleted ? null : author.toSummaryDto(),
            replyCount,
            getCreatedAt(),
            deleted ? null : editedAt
        );
    }
}
