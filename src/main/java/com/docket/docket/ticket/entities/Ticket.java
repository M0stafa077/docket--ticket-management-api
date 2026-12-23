package com.docket.docket.ticket.entities;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.project.entities.Project;
import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.dtos.MyTicketDto;
import com.docket.docket.ticket.dtos.SubIssueCountDto;
import com.docket.docket.ticket.dtos.TicketDto;
import com.docket.docket.ticket.dtos.TicketMentionDto;
import com.docket.docket.ticket.dtos.TicketParentDto;
import com.docket.docket.ticket.dtos.TicketSummaryDto;
import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket extends BaseEntity {

    public static final int TITLE_MAX_LENGTH = 255;
    public static final int BODY_MAX_LENGTH = 20_000;
    public static final int MAX_DEPTH = 5;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Project project;

    @Column(nullable = false, updatable = false)
    private int number;

    @Column(nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @Column(nullable = false, length = BODY_MAX_LENGTH)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Ticket parent;

    @ManyToMany
    @JoinTable(
        name = "ticket_labels",
        joinColumns = @JoinColumn(name = "ticket_id"),
        inverseJoinColumns = @JoinColumn(name = "label_id")
    )
    @OrderBy("name, id")
    @Getter(AccessLevel.NONE)
    private Set<Label> labels = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(
        name = "ticket_mentions",
        joinColumns = @JoinColumn(name = "ticket_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Getter(AccessLevel.NONE)
    private Set<User> mentions = new LinkedHashSet<>();

    public static Ticket of(
        Project project,
        int number,
        String title,
        String body,
        Set<User> mentionedUsers,
        TicketStatus status,
        TicketPriority priority,
        LocalDate dueDate,
        User assignee,
        User createdBy
    ) {
        Ticket ticket = new Ticket();
        ticket.project = project;
        ticket.number = number;
        ticket.title = title;
        ticket.body = body;
        ticket.mentions.addAll(mentionedUsers);
        ticket.status = status;
        ticket.priority = priority;
        ticket.dueDate = dueDate;
        ticket.assignee = assignee;
        ticket.createdBy = createdBy;
        return ticket;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public void changeBody(String body, Set<User> mentionedUsers) {
        this.body = body;
        MentionedUsers.replace(mentions, mentionedUsers);
    }

    public Set<User> mentionedUsers() {
        return new LinkedHashSet<>(mentions);
    }

    public boolean hasParent(UUID parentId) {
        return parent != null && parent.getId().equals(parentId);
    }

    public void changeParent(Ticket newParent) {
        parent = newParent;
    }

    public Optional<TicketChange> changeStatus(TicketStatus newStatus, User actor) {
        TicketStatus oldStatus = status;
        status = newStatus;
        return TicketChange.between(this, TicketField.STATUS, oldStatus, newStatus, actor);
    }

    public Optional<TicketChange> changePriority(TicketPriority newPriority, User actor) {
        TicketPriority oldPriority = priority;
        priority = newPriority;
        return TicketChange.between(this, TicketField.PRIORITY, oldPriority, newPriority, actor);
    }

    public Optional<TicketChange> changeDueDate(LocalDate newDueDate, User actor) {
        LocalDate oldDueDate = dueDate;
        dueDate = newDueDate;
        return TicketChange.between(this, TicketField.DUE_DATE, oldDueDate, newDueDate, actor);
    }

    public Optional<TicketChange> assignTo(User newAssignee, User actor) {
        if (assignee != null && assignee.getId().equals(newAssignee.getId())) {
            return Optional.empty();
        }
        return Optional.of(replaceAssignee(newAssignee, null, actor));
    }

    public Optional<TicketChange> unassign(User actor) {
        if (assignee == null) return Optional.empty();

        return Optional.of(replaceAssignee(null, null, actor));
    }

    public TicketChange unassignAfterAccessLoss(User actor) {
        return replaceAssignee(null, TicketChangeReason.ACCESS_LOST, actor);
    }

    private TicketChange replaceAssignee(User newAssignee, TicketChangeReason reason, User actor) {
        User oldAssignee = assignee;
        assignee = newAssignee;
        return TicketChange.ofAssignee(this, oldAssignee, newAssignee, reason, actor);
    }

    private UserSummaryDto assigneeSummary() {
        return assignee == null ? null : assignee.toSummaryDto();
    }

    private UUID parentId() {
        return parent == null ? null : parent.getId();
    }

    public String key() {
        return project.getKey() + "-" + number;
    }

    public TicketDto toDto(SubIssueCountDto subIssues, List<TicketMentionDto> ticketMentions) {
        return new TicketDto(
            getId(),
            project.getId(),
            number,
            key(),
            title,
            body,
            status,
            priority,
            dueDate,
            assigneeSummary(),
            createdBy.toSummaryDto(),
            labels.stream().map(Label::toDto).toList(),
            MentionedUsers.byEmail(mentions),
            ticketMentions,
            parent == null ? null : new TicketParentDto(parent.getId(), parent.getTitle(), parent.getStatus()),
            subIssues,
            getCreatedAt(),
            getUpdatedAt()
        );
    }

    public TicketSummaryDto toSummaryDto(List<LabelDto> labelDtos, SubIssueCountDto subIssues) {
        return new TicketSummaryDto(
            getId(),
            project.getId(),
            number,
            key(),
            title,
            status,
            priority,
            dueDate,
            assigneeSummary(),
            createdBy.toSummaryDto(),
            labelDtos,
            parentId(),
            subIssues,
            getCreatedAt(),
            getUpdatedAt()
        );
    }

    public MyTicketDto toMyTicketDto(List<LabelDto> labelDtos, SubIssueCountDto subIssues) {
        return new MyTicketDto(
            getId(),
            project.getId(),
            project.getName(),
            project.getSlug(),
            number,
            key(),
            title,
            status,
            priority,
            dueDate,
            assigneeSummary(),
            createdBy.toSummaryDto(),
            labelDtos,
            parentId(),
            subIssues,
            getCreatedAt(),
            getUpdatedAt()
        );
    }
}
