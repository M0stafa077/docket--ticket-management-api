package com.docket.docket.notification.repositories;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.notification.entities.Notification;
import com.docket.docket.ticket.repositories.AssigneeRepository;
import com.docket.docket.workspace.enums.WorkspaceRole;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    String SUBJECT_PROJECT = " join Project p on p.id = coalesce(n.project.id, t.project.id)";

    String JOINS = " from Notification n join n.recipient u left join n.ticket t left join n.comment c"
        + SUBJECT_PROJECT;

    String JOINS_WITH_DETAILS = " from Notification n join n.recipient u join fetch n.actor"
        + " left join fetch n.project left join fetch n.ticket t left join fetch t.project left join n.comment c"
        + SUBJECT_PROJECT;

    String VISIBLE = " u.id = :userId and p.workspace.id = :workspaceId"
        + " and (n.comment is null or c.deleted = false) and " + AssigneeRepository.CAN_BE_ASSIGNED;

    String MATCHES_UNREAD_FILTER = " and (:unreadOnly = false or n.readAt is null)";

    @Query(
        value = "select n" + JOINS_WITH_DETAILS + " where" + VISIBLE + MATCHES_UNREAD_FILTER,
        countQuery = "select count(n)" + JOINS + " where" + VISIBLE + MATCHES_UNREAD_FILTER
    )
    Page<Notification> findVisible(
        @Param("workspaceId") UUID workspaceId,
        @Param("userId") UUID userId,
        @Param("unreadOnly") boolean unreadOnly,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles,
        Pageable pageable
    );

    @Query("select count(n)" + JOINS + " where n.readAt is null and" + VISIBLE)
    long countVisibleUnread(
        @Param("workspaceId") UUID workspaceId,
        @Param("userId") UUID userId,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles
    );

    @Query("select count(n) > 0" + JOINS + " where n.id = :id and" + VISIBLE)
    boolean isVisible(
        @Param("id") UUID id,
        @Param("workspaceId") UUID workspaceId,
        @Param("userId") UUID userId,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles
    );

    @Modifying
    @Query("update Notification n set n.readAt = :now, n.updatedAt = :now where n.id = :id and n.readAt is null")
    int markRead(@Param("id") UUID id, @Param("now") Instant now);

    @Modifying
    @Query("update Notification n set n.readAt = :now, n.updatedAt = :now"
        + " where n.recipient.id = :userId and n.readAt is null"
        + " and (n.project.id in (select p.id from Project p where p.workspace.id = :workspaceId)"
        + " or n.ticket.id in (select t.id from Ticket t where t.project.workspace.id = :workspaceId))")
    int markAllRead(@Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId, @Param("now") Instant now);
}
