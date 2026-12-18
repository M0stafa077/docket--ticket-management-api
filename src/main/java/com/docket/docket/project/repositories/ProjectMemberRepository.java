package com.docket.docket.project.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.project.entities.ProjectMember;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {
}
