package com.docket.docket.tenant.entities;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.tenant.dtos.AdminTenantDto;
import com.docket.docket.user.entities.User;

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
@Table(name = "tenants")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tenant extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    public static Tenant of(String name, User createdBy) {
        Tenant tenant = new Tenant();
        tenant.name = name;
        tenant.createdBy = createdBy;
        return tenant;
    }

    public void rename(String name) {
        this.name = name;
    }

    public AdminTenantDto toAdminDto() {
        return new AdminTenantDto(getId(), name, getCreatedAt());
    }
}
