package com.docket.docket.user.entities;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.plan.enums.Plan;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.enums.SystemRole;
import com.docket.docket.workspace.entities.Workspace;
import com.docket.docket.workspace.entities.WorkspaceMembership;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    private String firstName;

    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private SystemRole systemRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plan plan;

    private Instant graceEndsAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pinned_workspace_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Workspace pinnedWorkspace;

    @OneToMany(mappedBy = "user")
    private Set<WorkspaceMembership> memberships = new HashSet<>();

    public static User register(String firstName, String lastName, String email, String passwordHash) {
        User user = new User();
        user.firstName = firstName;
        user.lastName = lastName;
        user.email = normalizeEmail(email);
        user.passwordHash = passwordHash;
        user.systemRole = SystemRole.USER;
        user.plan = Plan.FREE;
        return user;
    }

    public void changeSystemRole(SystemRole systemRole) {
        this.systemRole = systemRole;
    }

    public void changePlan(Plan plan, Instant graceEndsAt) {
        this.plan = plan;
        this.graceEndsAt = graceEndsAt;
    }

    public static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    public UserDto toDto() {
        return new UserDto(
            getId(),
            firstName,
            lastName,
            email,
            systemRole,
            plan
        );
    }

    public UserSummaryDto toSummaryDto() {
        return new UserSummaryDto(getId(), firstName, lastName, email);
    }
}
