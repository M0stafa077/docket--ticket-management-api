package com.docket.docket.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    @Query("""
        select u from User u
        left join fetch u.memberships m
        left join fetch m.tenant
        where u.email = :email
        """)
    Optional<User> findByEmailWithTenants(@Param("email") String email);
}
