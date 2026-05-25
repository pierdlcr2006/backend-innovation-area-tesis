package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamInvitationAlreadyResolvedException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;

public class TeamInvitation {

    private final InvitationId id;
    private final UserId invitedUserId;
    private final UserId invitedBy;
    private final TeamRole role;
    private final TeamInvitationStatus status;
    private final String message;
    private final Instant expiresAt;
    private final Instant respondedAt;
    private final Instant createdAt;

    public TeamInvitation(InvitationId id, UserId invitedUserId, UserId invitedBy, TeamRole role, TeamInvitationStatus status, String message, Instant expiresAt, Instant respondedAt, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "Invitation id is required");
        this.invitedUserId = Objects.requireNonNull(invitedUserId, "Invited user id is required");
        this.invitedBy = Objects.requireNonNull(invitedBy, "Inviter is required");
        this.role = Objects.requireNonNull(role, "Invitation role is required");
        this.status = Objects.requireNonNull(status, "Invitation status is required");
        this.message = blankToNull(message);
        this.expiresAt = Objects.requireNonNull(expiresAt, "Invitation expiration is required");
        this.respondedAt = respondedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "Invitation created date is required");
    }

    public static TeamInvitation create(UserId invitedUserId, UserId invitedBy, TeamRole role, String message, Instant expiresAt, Instant now) {
        return new TeamInvitation(InvitationId.newId(), invitedUserId, invitedBy, role, TeamInvitationStatus.PENDING, message, expiresAt, null, now);
    }

    public boolean pendingAt(Instant now) {
        return status == TeamInvitationStatus.PENDING && expiresAt.isAfter(now);
    }

    public TeamInvitation accept(Instant now) {
        ensurePending(now);
        return new TeamInvitation(id, invitedUserId, invitedBy, role, TeamInvitationStatus.ACCEPTED, message, expiresAt, now, createdAt);
    }

    public TeamInvitation reject(Instant now) {
        ensurePending(now);
        return new TeamInvitation(id, invitedUserId, invitedBy, role, TeamInvitationStatus.REJECTED, message, expiresAt, now, createdAt);
    }

    public TeamInvitation cancel(Instant now) {
        ensurePending(now);
        return new TeamInvitation(id, invitedUserId, invitedBy, role, TeamInvitationStatus.CANCELLED, message, expiresAt, now, createdAt);
    }

    public TeamInvitation expire(Instant now) {
        if (status != TeamInvitationStatus.PENDING) {
            return this;
        }
        return new TeamInvitation(id, invitedUserId, invitedBy, role, TeamInvitationStatus.EXPIRED, message, expiresAt, now, createdAt);
    }

    public InvitationId id() {
        return id;
    }

    public UserId invitedUserId() {
        return invitedUserId;
    }

    public UserId invitedBy() {
        return invitedBy;
    }

    public TeamRole role() {
        return role;
    }

    public TeamInvitationStatus status() {
        return status;
    }

    public String message() {
        return message;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant respondedAt() {
        return respondedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    private void ensurePending(Instant now) {
        if (!pendingAt(now)) {
            throw new TeamInvitationAlreadyResolvedException();
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
