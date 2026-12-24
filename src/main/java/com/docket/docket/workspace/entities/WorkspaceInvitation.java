package com.docket.docket.workspace.entities;

import java.time.Duration;
import java.time.Instant;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.user.entities.User;
import com.docket.docket.workspace.dtos.InvitationDto;
import com.docket.docket.workspace.enums.InvitationStatus;
import com.docket.docket.workspace.enums.WorkspaceRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workspace_invitations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkspaceInvitation extends BaseEntity {

    private static final Duration TTL = Duration.ofDays(7);

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Workspace workspace;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkspaceRole role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by", nullable = false)
    private User invitedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status;

    @Column(nullable = false)
    private Instant expiresAt;

    public static WorkspaceInvitation of(
        Workspace workspace,
        String email,
        WorkspaceRole role,
        User invitedBy,
        Instant now
    ) {
        WorkspaceInvitation invitation = new WorkspaceInvitation();
        invitation.workspace = workspace;
        invitation.email = User.normalizeEmail(email);
        invitation.role = role;
        invitation.invitedBy = invitedBy;
        invitation.status = InvitationStatus.PENDING;
        invitation.expiresAt = now.plus(TTL);
        return invitation;
    }

    public boolean isOpen(Instant now) {
        return status == InvitationStatus.PENDING && now.isBefore(expiresAt);
    }

    public void accept() {
        status = InvitationStatus.ACCEPTED;
    }

    public void decline() {
        status = InvitationStatus.DECLINED;
    }

    public void revoke() {
        status = InvitationStatus.REVOKED;
    }

    public InvitationDto toDto() {
        return new InvitationDto(
            getId(),
            workspace.getId(),
            workspace.getName(),
            email,
            role,
            status,
            expiresAt
        );
    }
}
