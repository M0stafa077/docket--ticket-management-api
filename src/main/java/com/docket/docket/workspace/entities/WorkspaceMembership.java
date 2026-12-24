package com.docket.docket.tenant.entities;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.exceptions.TenantAccessDeniedException;
import com.docket.docket.user.entities.User;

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
    name = "tenant_memberships",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {  "tenant_id", "user_id" }
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TenantMembership extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TenantRole role;

    public static TenantMembership of(Tenant tenant, User user, TenantRole role) {
        TenantMembership membership = new TenantMembership();
        membership.tenant = tenant;
        membership.user = user;
        membership.role = role;
        return membership;
    }

    public TenantMembership require(TenantPermission permission) {
        if (!role.can(permission)) {
            throw new TenantAccessDeniedException();
        }
        return this;
    }

    public void changeRole(TenantRole role) {
        this.role = role;
    }

    public TenantDto toTenantDto() {
        return new TenantDto(tenant.getId(), tenant.getName(), role);
    }

    public TenantMemberDto toMemberDto() {
        return new TenantMemberDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            role
        );
    }
}
