package com.docket.docket.project.repositories;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.project.entities.ProjectMember;
import com.docket.docket.user.entities.User;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {

    @Query(
        value = "select u from User u join Project p on p.id = :projectId where " + ProjectRepository.HAS_ACCESS,
        countQuery = "select count(u) from User u join Project p on p.id = :projectId where "
            + ProjectRepository.HAS_ACCESS
    )
    Page<User> findEffectiveMembers(@Param("projectId") UUID projectId, Pageable pageable);

    @Query("select pm.user.id from ProjectMember pm where pm.project.id = :projectId and pm.user.id in :userIds")
    Set<UUID> findDirectUserIds(@Param("projectId") UUID projectId, @Param("userIds") Collection<UUID> userIds);

    long deleteByProjectIdAndUserId(UUID projectId, UUID userId);

    @Modifying
    @Query("""
        delete from ProjectMember pm
        where pm.user.id = :userId
        and pm.project.id in (select p.id from Project p where p.workspace.id = :workspaceId)
        """)
    int deleteAllInWorkspace(@Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId);
}
