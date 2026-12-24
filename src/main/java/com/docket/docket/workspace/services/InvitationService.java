package com.docket.docket.tenant.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.InvitationDto;
import com.docket.docket.tenant.dtos.InviteRequest;
import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.entities.TenantInvitation;
import com.docket.docket.tenant.entities.TenantMembership;
import com.docket.docket.tenant.enums.InvitationStatus;
import com.docket.docket.tenant.enums.TenantPermission;
import com.docket.docket.tenant.enums.TenantRole;
import com.docket.docket.tenant.exceptions.AlreadyTenantMemberException;
import com.docket.docket.tenant.exceptions.InvalidInvitationRoleException;
import com.docket.docket.tenant.exceptions.InvitationAlreadyPendingException;
import com.docket.docket.tenant.exceptions.InvitationNotFoundException;
import com.docket.docket.tenant.repositories.TenantInvitationRepository;
import com.docket.docket.tenant.repositories.TenantMembershipRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvitationService {

    private static final Sort BY_CREATED_AT = Sort.by("createdAt");

    private final TenantInvitationRepository invitations;
    private final TenantMembershipRepository memberships;
    private final TenantAccess access;

    @Transactional
    public InvitationDto invite(UUID tenantId, InviteRequest request, User user) {
        TenantMembership membership = access.require(tenantId, user, TenantPermission.INVITE_MEMBERS);
        if (request.role() == TenantRole.OWNER) {
            throw new InvalidInvitationRoleException();
        }
        if (request.role() == TenantRole.ADMIN) {
            membership.require(TenantPermission.INVITE_ADMINS);
        }
        String email = User.normalizeEmail(request.email());
        Instant now = Instant.now();
        if (memberships.existsByTenantIdAndUserEmail(tenantId, email)) {
            throw new AlreadyTenantMemberException();
        }
        if (invitations.existsByTenantIdAndEmailAndStatusAndExpiresAtAfter(
                tenantId, email, InvitationStatus.PENDING, now)) {
            throw new InvitationAlreadyPendingException();
        }
        return invitations.save(TenantInvitation.of(membership.getTenant(), email, request.role(), user, now)).toDto();
    }

    @Transactional(readOnly = true)
    public PageDto<InvitationDto> listForTenant(UUID tenantId, PageQuery page, User user) {
        access.require(tenantId, user, TenantPermission.INVITE_MEMBERS);
        return PageDto.of(
            invitations.findByTenantIdAndStatusAndExpiresAtAfter(
                tenantId, InvitationStatus.PENDING,
                Instant.now(),
                page.toPageable(BY_CREATED_AT)
            )
            .map(TenantInvitation::toDto));
    }

    @Transactional
    public void revoke(UUID tenantId, UUID invitationId, User user) {
        access.require(tenantId, user, TenantPermission.INVITE_MEMBERS);
        TenantInvitation invitation = invitations.findByIdAndTenantId(invitationId, tenantId)
            .filter(found -> found.isOpen(Instant.now()))
            .orElseThrow(InvitationNotFoundException::new);
        invitation.revoke();
    }

    @Transactional(readOnly = true)
    public PageDto<InvitationDto> listMine(User user, PageQuery page) {
        return PageDto.of(
            invitations.findByEmailAndStatusAndExpiresAtAfter(
                user.getEmail(),
                InvitationStatus.PENDING,
                Instant.now(),
                page.toPageable(BY_CREATED_AT)
            )
            .map(TenantInvitation::toDto));
    }

    @Transactional
    public TenantDto accept(UUID invitationId, User user) {
        TenantInvitation invitation = openInvitationOf(invitationId, user);
        invitation.accept();
        return memberships.save(TenantMembership.of(invitation.getTenant(), user, invitation.getRole()))
            .toTenantDto();
    }

    @Transactional
    public void decline(UUID invitationId, User user) {
        openInvitationOf(invitationId, user).decline();
    }

    private TenantInvitation openInvitationOf(UUID invitationId, User user) {
        return invitations.pessimisticWriteLockById(invitationId)
            .filter(found -> found.getEmail().equals(user.getEmail()) && found.isOpen(Instant.now()))
            .orElseThrow(InvitationNotFoundException::new);
    }
}
