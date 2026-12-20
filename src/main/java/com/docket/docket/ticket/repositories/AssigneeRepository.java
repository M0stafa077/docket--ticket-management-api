package com.docket.docket.ticket.repositories;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.docket.docket.project.repositories.ProjectRepository;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.user.entities.User;

public interface AssigneeRepository extends Repository<User, UUID> {

    Set<TenantRole> ALL_PROJECTS_ROLES = TenantRole.allWith(TenantPermission.VIEW_ALL_PROJECTS);

    String CAN_BE_ASSIGNED = "(" + ProjectRepository.HAS_ACCESS + """
        or exists (select 1 from TenantMembership tm
            where tm.tenant = p.tenant and tm.user = u and tm.role in :allProjectsRoles))
        """;

    @Query(
        value = "select u from User u join Project p on p.id = :projectId where " + CAN_BE_ASSIGNED,
        countQuery = "select count(u) from User u join Project p on p.id = :projectId where " + CAN_BE_ASSIGNED
    )
    Page<User> findAssignable(
        @Param("projectId") UUID projectId,
        @Param("allProjectsRoles") Collection<TenantRole> allProjectsRoles,
        Pageable pageable
    );

    @Query("select u from User u join Project p on p.id = :projectId where u.id = :userId and " + CAN_BE_ASSIGNED)
    Optional<User> findAssignableById(
        @Param("projectId") UUID projectId,
        @Param("userId") UUID userId,
        @Param("allProjectsRoles") Collection<TenantRole> allProjectsRoles
    );
}
