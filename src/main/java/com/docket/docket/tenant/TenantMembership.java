package com.docket.docket.tenant;

import com.docket.docket.common.BaseEntity;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.user.User;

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
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TenantRole role;
}
