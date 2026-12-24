package com.docket.docket.ticket.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.docket.docket.project.repositories.ProjectRepository;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.enums.WorkspaceRole;

public interface AssigneeRepository extends Repository<User, UUID> {

    Set<WorkspaceRole> ALL_PROJECTS_ROLES = WorkspaceRole.allWith(WorkspacePermission.VIEW_ALL_PROJECTS);

    String CAN_BE_ASSIGNED = "(" + ProjectRepository.HAS_ACCESS + """
        or exists (select 1 from WorkspaceMembership tm
            where tm.workspace = p.workspace and tm.user = u and tm.role in :allProjectsRoles))
        """;

    String MATCHES_PATTERN = "(lower(u.firstName) like lower(:pattern)" + LikePattern.ESCAPE_CLAUSE
        + " or lower(u.lastName) like lower(:pattern)" + LikePattern.ESCAPE_CLAUSE
        + " or lower(u.email) like lower(:pattern)" + LikePattern.ESCAPE_CLAUSE + ")";

    @Query(
        value = "select u from User u join Project p on p.id = :projectId where " + CAN_BE_ASSIGNED,
        countQuery = "select count(u) from User u join Project p on p.id = :projectId where " + CAN_BE_ASSIGNED
    )
    Page<User> findAssignable(
        @Param("projectId") UUID projectId,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles,
        Pageable pageable
    );

    @Query(
        value = "select u from User u join Project p on p.id = :projectId where " + MATCHES_PATTERN
            + " and " + CAN_BE_ASSIGNED,
        countQuery = "select count(u) from User u join Project p on p.id = :projectId where " + MATCHES_PATTERN
            + " and " + CAN_BE_ASSIGNED
    )
    Page<User> findAssignableMatching(
        @Param("projectId") UUID projectId,
        @Param("pattern") String pattern,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles,
        Pageable pageable
    );

    @Query("select u from User u join Project p on p.id = :projectId where u.id = :userId and " + CAN_BE_ASSIGNED)
    Optional<User> findAssignableById(
        @Param("projectId") UUID projectId,
        @Param("userId") UUID userId,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles
    );

    @Query("select u from User u join Project p on p.id = :projectId where u.id in :userIds and " + CAN_BE_ASSIGNED)
    List<User> findAssignableByIds(
        @Param("projectId") UUID projectId,
        @Param("userIds") Collection<UUID> userIds,
        @Param("allProjectsRoles") Collection<WorkspaceRole> allProjectsRoles
    );
}
