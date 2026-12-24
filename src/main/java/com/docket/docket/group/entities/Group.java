package com.docket.docket.group.entities;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.group.dtos.GroupDto;
import com.docket.docket.workspace.entities.Workspace;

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
    name = "groups",
    uniqueConstraints = @UniqueConstraint(
        columnNames = { "workspace_id", "name" }
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Group extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Workspace workspace;

    public static Group of(Workspace workspace, String name) {
        Group group = new Group();
        group.workspace = workspace;
        group.name = name;
        return group;
    }

    public void rename(String name) {
        this.name = name;
    }

    public GroupDto toDto() {
        return new GroupDto(getId(), name);
    }
}
