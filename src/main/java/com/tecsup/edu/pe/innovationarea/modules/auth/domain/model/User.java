package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.UserDisabledException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class User {

    private final UserId id;
    private final Email email;
    private final String passwordHash;
    private final String fullName;
    private final AuthProvider provider;
    private final String providerId;
    private final UserStatus status;
    private final Set<Role> roles;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant lastLoginAt;

    public User(
            UserId id,
            Email email,
            String passwordHash,
            String fullName,
            AuthProvider provider,
            String providerId,
            UserStatus status,
            Set<Role> roles,
            Instant createdAt,
            Instant updatedAt,
            Instant lastLoginAt
    ) {
        this.id = Objects.requireNonNull(id, "User id is required");
        this.email = Objects.requireNonNull(email, "Email is required");
        this.passwordHash = passwordHash;
        this.fullName = Objects.requireNonNull(fullName, "Full name is required");
        this.provider = Objects.requireNonNull(provider, "Auth provider is required");
        this.providerId = providerId;
        this.status = Objects.requireNonNull(status, "User status is required");
        this.roles = new HashSet<>(Objects.requireNonNullElse(roles, Set.of()));
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastLoginAt = lastLoginAt;
    }

    public static User googleUser(UserId id, Email email, String fullName, String googleId, Role defaultRole, Instant now) {
        return new User(id, email, null, fullName, AuthProvider.GOOGLE, googleId, UserStatus.ACTIVE, Set.of(defaultRole), now, now, null);
    }

    public void ensureCanAuthenticate() {
        if (status != UserStatus.ACTIVE) {
            throw new UserDisabledException("User account is not active");
        }
    }

    public Set<String> roleCodes() {
        Set<String> codes = new HashSet<>();
        for (Role role : roles) {
            if (role.active()) {
                codes.add(role.code().value());
            }
        }
        return codes;
    }

    public Set<String> permissionCodes() {
        Set<String> codes = new HashSet<>();
        for (Role role : roles) {
            if (!role.active()) {
                continue;
            }
            for (Permission permission : role.permissions()) {
                if (permission.active()) {
                    codes.add(permission.code().value());
                }
            }
        }
        return codes;
    }

    public User markLogin(Instant now) {
        return new User(id, email, passwordHash, fullName, provider, providerId, status, roles, createdAt, now, now);
    }

    public User changePassword(String newPasswordHash, Instant now) {
        return new User(id, email, Objects.requireNonNull(newPasswordHash, "Password hash is required"), fullName, provider, providerId, status, roles, createdAt, now, lastLoginAt);
    }

    public User activateWithPassword(String newPasswordHash, Instant now) {
        return new User(id, email, Objects.requireNonNull(newPasswordHash, "Password hash is required"), fullName, provider, providerId, UserStatus.ACTIVE, roles, createdAt, now, lastLoginAt);
    }

    public UserId id() {
        return id;
    }

    public Email email() {
        return email;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public String fullName() {
        return fullName;
    }

    public AuthProvider provider() {
        return provider;
    }

    public String providerId() {
        return providerId;
    }

    public UserStatus status() {
        return status;
    }

    public Set<Role> roles() {
        return Collections.unmodifiableSet(roles);
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant lastLoginAt() {
        return lastLoginAt;
    }
}
