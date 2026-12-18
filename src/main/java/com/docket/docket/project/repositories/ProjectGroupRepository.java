package com.docket.docket.project.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docket.docket.project.entities.ProjectGroup;

public interface ProjectGroupRepository extends JpaRepository<ProjectGroup, UUID> {

    boolean existsByProjectIdAndGroupId(UUID projectId, UUID groupId);

    @EntityGraph(attributePaths = "group")
    Page<ProjectGroup> findByProjectId(UUID projectId, Pageable pageable);

    long deleteByProjectIdAndGroupId(UUID projectId, UUID groupId);
}
