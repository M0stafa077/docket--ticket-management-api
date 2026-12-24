package com.docket.docket.project.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.project.entities.Project;

import jakarta.persistence.LockModeType;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    String HAS_ACCESS = """
        (exists (select 1 from ProjectMember pm where pm.project = p and pm.user = u)
        or exists (select 1 from ProjectGroup pg, GroupMember gm
            where pg.project = p and gm.group = pg.group and gm.user = u))
        """;

    Page<Project> findByWorkspaceId(UUID workspaceId, Pageable pageable);

    Optional<Project> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    boolean existsByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id and p.workspace.id = :workspaceId")
    Optional<Project> pessimisticWriteLockByIdAndWorkspaceId(
        @Param("id") UUID id,
        @Param("workspaceId") UUID workspaceId
    );

    @Query(
        value = "select p from Project p join User u on u.id = :userId"
            + " where p.workspace.id = :workspaceId and " + HAS_ACCESS,
        countQuery = "select count(p) from Project p join User u on u.id = :userId"
            + " where p.workspace.id = :workspaceId and " + HAS_ACCESS
    )
    Page<Project> findVisibleTo(
        @Param("workspaceId") UUID workspaceId,
        @Param("userId") UUID userId,
        Pageable pageable
    );

    @Query(nativeQuery = true,
        value = "select exists (select 1 from project_keys where workspace_id = :workspaceId and key = :key)")
    boolean isKeyTaken(@Param("workspaceId") UUID workspaceId, @Param("key") String key);

    @Query(nativeQuery = true, value = """
        select exists (select 1 from project_keys
            where workspace_id = :workspaceId and key = :key and project_id <> :projectId)
        """)
    boolean isKeyTakenByOtherProject(
        @Param("workspaceId") UUID workspaceId,
        @Param("key") String key,
        @Param("projectId") UUID projectId
    );

    @Query(nativeQuery = true,
        value = "select project_id from project_keys where workspace_id = :workspaceId and key = :key")
    Optional<UUID> findIdByKey(@Param("workspaceId") UUID workspaceId, @Param("key") String key);

    @Modifying
    @Query(nativeQuery = true, value = """
        insert into project_keys (workspace_id, key, project_id, is_current)
        values (:workspaceId, :key, :projectId, true)
        """)
    void insertCurrentKey(
        @Param("workspaceId") UUID workspaceId,
        @Param("key") String key,
        @Param("projectId") UUID projectId
    );

    @Modifying
    @Query(nativeQuery = true,
        value = "update project_keys set is_current = false where project_id = :projectId and is_current")
    void clearCurrentKey(@Param("projectId") UUID projectId);

    @Modifying
    @Query(nativeQuery = true,
        value = "update project_keys set is_current = true where project_id = :projectId and key = :key")
    int restoreOldKey(@Param("projectId") UUID projectId, @Param("key") String key);

    @Query(nativeQuery = true, value = """
        update projects set ticket_counter = ticket_counter + 1
        where id = :projectId and workspace_id = :workspaceId
        returning ticket_counter
        """)
    Optional<Integer> incrementTicketCounter(
        @Param("workspaceId") UUID workspaceId,
        @Param("projectId") UUID projectId
    );

    @Query("select count(p) > 0 from Project p join User u on u.id = :userId"
        + " where p.id = :projectId and p.workspace.id = :workspaceId and " + HAS_ACCESS)
    boolean hasAccess(
        @Param("workspaceId") UUID workspaceId,
        @Param("projectId") UUID projectId,
        @Param("userId") UUID userId
    );
}
