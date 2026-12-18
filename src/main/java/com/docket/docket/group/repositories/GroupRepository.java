package com.docket.docket.group.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.group.entities.Group;

public interface GroupRepository extends JpaRepository<Group, UUID> {
    
}
