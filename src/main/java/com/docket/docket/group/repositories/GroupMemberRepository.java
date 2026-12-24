package com.docket.docket.group.repositories;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.group.entities.GroupMember;

public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {

    @EntityGraph(attributePaths = "user")
    Page<GroupMember> findByGroupId(UUID groupId, Pageable pageable);

    @Query("select gm.user.id from GroupMember gm where gm.group.id = :groupId and gm.user.id in :userIds")
    Set<UUID> findUserIdsIn(@Param("groupId") UUID groupId, @Param("userIds") Collection<UUID> userIds);

    long deleteByGroupIdAndUserId(UUID groupId, UUID userId);

    @Modifying
    @Query("""
        delete from GroupMember gm
        where gm.user.id = :userId
        and gm.group.id in (select g.id from Group g where g.workspace.id = :workspaceId)
        """)
    int deleteAllInWorkspace(@Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId);
}
