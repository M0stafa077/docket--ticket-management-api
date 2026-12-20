package com.docket.docket.project.entities;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.project.dtos.ProjectDto;
import com.docket.docket.project.services.ProjectKeys;
import com.docket.docket.tenant.entities.Tenant;
import com.docket.docket.user.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "projects",
    uniqueConstraints = @UniqueConstraint(
        columnNames = { "tenant_id", "slug" }
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Tenant tenant;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 64)
    private String slug;

    @Column(nullable = false, length = ProjectKeys.MAX_LENGTH)
    private String key;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    public static Project of(Tenant tenant, String name, String slug, String key, User createdBy) {
        Project project = new Project();
        project.tenant = tenant;
        project.name = name;
        project.slug = slug;
        project.key = key;
        project.createdBy = createdBy;
        return project;
    }

    public void update(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    public void changeKey(String key) {
        this.key = key;
    }

    public ProjectDto toDto() {
        return new ProjectDto(getId(), tenant.getId(), name, slug, key);
    }
}
