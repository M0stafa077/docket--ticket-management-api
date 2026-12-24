package com.docket.docket.ticket.services;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.project.services.ProjectService;
import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.dtos.MyTicketDto;
import com.docket.docket.ticket.dtos.MyTicketFilter;
import com.docket.docket.ticket.dtos.SubIssueCountDto;
import com.docket.docket.ticket.dtos.TicketFilter;
import com.docket.docket.ticket.dtos.TicketSectionDto;
import com.docket.docket.ticket.dtos.TicketSummaryDto;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketSectionType;
import com.docket.docket.ticket.enums.TicketStatus;
import com.docket.docket.ticket.exceptions.TicketNotFoundException;
import com.docket.docket.ticket.repositories.AssigneeCount;
import com.docket.docket.ticket.repositories.TicketLabel;
import com.docket.docket.ticket.repositories.TicketRepository;
import com.docket.docket.ticket.repositories.TicketScope;
import com.docket.docket.ticket.repositories.TicketSearchRepository;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;
import com.docket.docket.workspace.services.WorkspaceAccess;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketSearchService {

    private static final Sort OLDEST_FIRST = Sort.by("createdAt");

    private final TicketSearchRepository search;
    private final TicketRepository tickets;
    private final UserRepository users;
    private final ProjectService projectService;
    private final WorkspaceAccess access;

    @Transactional(readOnly = true)
    public PageDto<TicketSummaryDto> list(
        UUID workspaceId,
        UUID projectId,
        TicketFilter filter,
        PageQuery page,
        User user
    ) {
        projectService.requireAccess(workspaceId, projectId, user);
        return summaries(search.find(new TicketScope.InProject(projectId), filter, page.toPageable(Sort.unsorted())));
    }

    @Transactional(readOnly = true)
    public PageDto<TicketSummaryDto> subIssues(
        UUID workspaceId,
        UUID projectId,
        UUID ticketId,
        PageQuery page,
        User user
    ) {
        projectService.requireAccess(workspaceId, projectId, user);
        if (!tickets.existsByIdAndProjectId(ticketId, projectId)) {
            throw new TicketNotFoundException();
        }
        return summaries(tickets.findByParentId(ticketId, page.toPageable(OLDEST_FIRST)));
    }

    @Transactional(readOnly = true)
    public PageDto<TicketSectionDto> sections(
        UUID workspaceId,
        UUID projectId,
        TicketSectionType by,
        TicketFilter filter,
        PageQuery page,
        User user
    ) {
        projectService.requireAccess(workspaceId, projectId, user);
        TicketScope scope = new TicketScope.InProject(projectId);
        return switch (by) {
            case STATUS -> everyValue(TicketStatus.values(), search.countByStatus(scope, filter));
            case PRIORITY -> everyValue(TicketPriority.values(), search.countByPriority(scope, filter));
            case ASSIGNEE -> assigneeSections(search.countByAssignee(scope, filter, page.toPageable(Sort.unsorted())));
        };
    }

    @Transactional(readOnly = true)
    public PageDto<MyTicketDto> myTickets(UUID workspaceId, MyTicketFilter filter, PageQuery page, User user) {
        access.membershipOf(workspaceId, user);
        Page<Ticket> found = search.find(
            new TicketScope.AssignedInWorkspace(workspaceId, user.getId()),
            filter.toTicketFilter(),
            page.toPageable(Sort.unsorted())
        );
        Map<UUID, List<LabelDto>> labels = labelsOf(found.getContent());
        Map<UUID, SubIssueCountDto> counts = subIssueCountsOf(found.getContent());
        return PageDto.of(found.map(ticket -> ticket.toMyTicketDto(
            labels.getOrDefault(ticket.getId(), List.of()),
            counts.getOrDefault(ticket.getId(), SubIssueCountDto.NONE)
        )));
    }

    private PageDto<TicketSummaryDto> summaries(Page<Ticket> found) {
        Map<UUID, List<LabelDto>> labels = labelsOf(found.getContent());
        Map<UUID, SubIssueCountDto> counts = subIssueCountsOf(found.getContent());
        return PageDto.of(found.map(ticket -> ticket.toSummaryDto(
            labels.getOrDefault(ticket.getId(), List.of()),
            counts.getOrDefault(ticket.getId(), SubIssueCountDto.NONE)
        )));
    }

    private Map<UUID, SubIssueCountDto> subIssueCountsOf(List<Ticket> page) {
        return tickets.subIssueCountsOf(page.stream().map(Ticket::getId).toList());
    }

    private static <K> PageDto<TicketSectionDto> everyValue(K[] values, Map<K, Long> totals) {
        List<TicketSectionDto> items = Arrays.stream(values)
            .map(value -> new TicketSectionDto(value, totals.getOrDefault(value, 0L)))
            .toList();
        return new PageDto<>(items, 0, items.size(), items.size(), 1);
    }

    private PageDto<TicketSectionDto> assigneeSections(Page<AssigneeCount> counts) {
        List<UUID> ids = counts.stream().map(AssigneeCount::assigneeId).filter(Objects::nonNull).toList();
        Map<UUID, UserSummaryDto> assignees = users.findAllById(ids).stream()
            .collect(Collectors.toMap(User::getId, User::toSummaryDto));
        return PageDto.of(counts.map(count -> new TicketSectionDto(
            count.assigneeId() == null ? null : assignees.get(count.assigneeId()),
            count.total()
        )));
    }

    private Map<UUID, List<LabelDto>> labelsOf(List<Ticket> page) {
        if (page.isEmpty()) return Map.of();

        return tickets.findLabelsByTicketIds(page.stream().map(Ticket::getId).toList()).stream()
            .collect(Collectors.groupingBy(
                TicketLabel::ticketId,
                Collectors.mapping(ticketLabel -> ticketLabel.label().toDto(), Collectors.toList())
            ));
    }
}
