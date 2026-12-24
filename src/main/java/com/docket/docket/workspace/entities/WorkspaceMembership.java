package com.docket.docket.workspace.entities;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.WorkspaceDto;
import com.docket.docket.workspace.dtos.WorkspaceMemberDto;
import com.docket.docket.workspace.enums.WorkspacePermission;
import com.docket.docket.workspace.enums.WorkspaceRole;
import com.docket.docket.workspace.exceptions.WorkspaceAccessDeniedException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
    name = "workspace_memberships",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {  "workspace_id", "user_id" }
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkspaceMembership extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Workspace workspace;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkspaceRole role;

    public static WorkspaceMembership of(Workspace workspace, User user, WorkspaceRole role) {
        WorkspaceMembership membership = new WorkspaceMembership();
        membership.workspace = workspace;
        membership.user = user;
        membership.role = role;
        return membership;
    }

    public WorkspaceMembership require(WorkspacePermission permission) {
        if (!role.can(permission)) {
            throw new WorkspaceAccessDeniedException();
        }
        return this;
    }

    public void changeRole(WorkspaceRole role) {
        this.role = role;
    }

    public WorkspaceDto toWorkspaceDto() {
        return new WorkspaceDto(workspace.getId(), workspace.getName(), role);
    }

    public WorkspaceMemberDto toMemberDto() {
        return new WorkspaceMemberDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            role
        );
    }
}
