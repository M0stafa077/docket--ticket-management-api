package com.docket.docket.group.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.group.GroupMember;

public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {
    
}
