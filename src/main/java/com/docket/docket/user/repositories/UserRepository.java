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
        left join fetch m.tenant
        where u.email = :email
        """)
    Optional<User> findByEmailWithTenants(@Param("email") String email);

    @Modifying
    @Query("update User u set u.pinnedTenant = null where u.id = :userId and u.pinnedTenant.id = :tenantId")
    int clearPinnedTenant(@Param("userId") UUID userId, @Param("tenantId") UUID tenantId);
}
