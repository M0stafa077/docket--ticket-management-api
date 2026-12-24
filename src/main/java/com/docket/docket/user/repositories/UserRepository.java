package com.docket.docket.user.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.user.entities.User;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    @Query("""
        select u from User u
        left join fetch u.memberships m
        left join fetch m.workspace
        where u.email = :email
        """)
    Optional<User> findByEmailWithWorkspaces(@Param("email") String email);

    @Modifying
    @Query("update User u set u.pinnedWorkspace = null where u.id = :userId and u.pinnedWorkspace.id = :workspaceId")
    int clearPinnedWorkspace(@Param("userId") UUID userId, @Param("workspaceId") UUID workspaceId);
}
