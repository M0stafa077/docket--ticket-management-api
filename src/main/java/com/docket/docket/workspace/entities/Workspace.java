package com.docket.docket.workspace.entities;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.AdminWorkspaceDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workspaces")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Workspace extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    public static Workspace of(String name, User createdBy) {
        Workspace workspace = new Workspace();
        workspace.name = name;
        workspace.createdBy = createdBy;
        return workspace;
    }

    public void rename(String name) {
        this.name = name;
    }

    public AdminWorkspaceDto toAdminDto() {
        return new AdminWorkspaceDto(getId(), name, getCreatedAt());
    }
}
