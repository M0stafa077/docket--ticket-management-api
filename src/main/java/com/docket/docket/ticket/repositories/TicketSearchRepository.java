package com.docket.docket.ticket.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.docket.docket.ticket.dtos.TicketFilter;
import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.enums.TicketPriority;
import com.docket.docket.ticket.enums.TicketStatus;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TicketSearchRepository {

    private static final String FROM = " from Ticket t join t.project p left join t.assignee u";
    private static final String FETCH_FROM =
        " from Ticket t join fetch t.project p left join fetch t.assignee u join fetch t.createdBy";

    private final EntityManager entityManager;

    public Page<Ticket> find(TicketScope scope, TicketFilter filter, Pageable pageable) {
        Where where = Where.of(scope, filter);
        long total = where.bind(entityManager.createQuery("select count(t)" + FROM + where.clause(), Long.class))
            .getSingleResult();
        if (total == 0) return Page.empty(pageable);

        List<Ticket> content = where.bind(entityManager.createQuery(
                "select t" + FETCH_FROM + where.clause() + " order by t.createdAt desc, t.id", Ticket.class))
            .setFirstResult((int) pageable.getOffset())
            .setMaxResults(pageable.getPageSize())
            .getResultList();
        return new PageImpl<>(content, pageable, total);
    }

    public Map<TicketStatus, Long> countByStatus(TicketScope scope, TicketFilter filter) {
        return countBy("t.status", TicketStatus.class, scope, filter);
    }

    public Map<TicketPriority, Long> countByPriority(TicketScope scope, TicketFilter filter) {
        return countBy("t.priority", TicketPriority.class, scope, filter);
    }

    public Page<AssigneeCount> countByAssignee(TicketScope scope, TicketFilter filter, Pageable pageable) {
        Where where = Where.of(scope, filter);
        Tuple sizes = where.bind(entityManager.createQuery(
                "select count(distinct t.assignee.id), count(t) - count(t.assignee.id)" + FROM + where.clause(),
                Tuple.class))
            .getSingleResult();
        long total = sizes.get(0, Long.class) + (sizes.get(1, Long.class) > 0 ? 1 : 0);
        if (total == 0) return Page.empty(pageable);

        List<AssigneeCount> content = where.bind(entityManager.createQuery(
                "select new com.docket.docket.ticket.repositories.AssigneeCount(u.id, count(t))" + FROM
                    + where.clause() + " group by u.id, u.email order by u.email asc nulls first, u.id",
                AssigneeCount.class))
            .setFirstResult((int) pageable.getOffset())
            .setMaxResults(pageable.getPageSize())
            .getResultList();
        return new PageImpl<>(content, pageable, total);
    }

    private <K> Map<K, Long> countBy(String path, Class<K> keyType, TicketScope scope, TicketFilter filter) {
        Where where = Where.of(scope, filter);
        return where.bind(entityManager.createQuery(
                "select " + path + ", count(t)" + FROM + where.clause() + " group by " + path, Tuple.class))
            .getResultStream()
            .collect(Collectors.toMap(row -> row.get(0, keyType), row -> row.get(1, Long.class)));
    }

    private record Where(String clause, Map<String, Object> params) {

        static Where of(TicketScope scope, TicketFilter filter) {
            List<String> conditions = new ArrayList<>();
            Map<String, Object> params = new HashMap<>();
            switch (scope) {
                case TicketScope.InProject inProject -> {
                    conditions.add("p.id = :projectId");
                    params.put("projectId", inProject.projectId());
                }
                case TicketScope.AssignedInWorkspace assigned -> {
                    conditions.add("p.workspace.id = :workspaceId and u.id = :userId and "
                        + AssigneeRepository.CAN_BE_ASSIGNED);
                    params.put("workspaceId", assigned.workspaceId());
                    params.put("userId", assigned.userId());
                    params.put("allProjectsRoles", AssigneeRepository.ALL_PROJECTS_ROLES);
                }
            }
            if (filter.q() != null) {
                List<String> search = new ArrayList<>();
                search.add("lower(t.title) like lower(:titlePattern)" + LikePattern.ESCAPE_CLAUSE);
                params.put("titlePattern", LikePattern.containing(filter.q()));
                TicketReference.parse(filter.q().strip()).ifPresent(reference -> {
                    search.add("t.number = :ticketNumber" + (reference.hasProjectKey() ? " and p.key = :projectKey" : ""));
                    params.put("ticketNumber", reference.number());
                    if (reference.hasProjectKey()) {
                        params.put("projectKey", reference.projectKey());
                    }
                });
                conditions.add("(" + String.join(" or ", search) + ")");
            }
            if (!filter.status().isEmpty()) {
                conditions.add("t.status in :statuses");
                params.put("statuses", filter.status());
            }
            if (!filter.priority().isEmpty()) {
                conditions.add("t.priority in :priorities");
                params.put("priorities", filter.priority());
            }
            List<String> assignee = new ArrayList<>();
            if (!filter.assigneeId().isEmpty()) {
                assignee.add("t.assignee.id in :assigneeIds");
                params.put("assigneeIds", filter.assigneeId());
            }
            if (filter.unassigned()) {
                assignee.add("t.assignee is null");
            }
            if (!assignee.isEmpty()) {
                conditions.add("(" + String.join(" or ", assignee) + ")");
            }
            if (!filter.labelId().isEmpty()) {
                conditions.add("exists (select 1 from Ticket lt join lt.labels l"
                    + " where lt = t and l.id in :labelIds)");
                params.put("labelIds", filter.labelId());
            }
            return new Where(" where " + String.join(" and ", conditions), params);
        }

        <T> TypedQuery<T> bind(TypedQuery<T> query) {
            params.forEach(query::setParameter);
            return query;
        }
    }
}
