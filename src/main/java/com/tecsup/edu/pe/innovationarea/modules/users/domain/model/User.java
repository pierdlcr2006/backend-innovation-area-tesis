package com.tecsup.edu.pe.innovationarea.modules.users.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.InvalidUserStatusException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.RoleAssignmentNotAllowedException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.AreaCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class User {

    private final UserId id;
    private final String firstName;
    private final String lastName;
    private final Email institutionalEmail;
    private final String passwordHash;
    private final Email personalEmail;
    private final Dni dni;
    private final PhoneNumber phone;
    private final String photoUrl;
    private final CampusCode campusCode;
    private final CareerCode careerCode;
    private final AreaCode areaCode;
    private final UserType userType;
    private final UserStatus status;
    private final AuthProvider provider;
    private final String providerId;
    private final Set<UserRole> roles;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant lastLoginAt;

    public User(
            UserId id,
            String firstName,
            String lastName,
            Email institutionalEmail,
            String passwordHash,
            Email personalEmail,
            Dni dni,
            PhoneNumber phone,
            String photoUrl,
            CampusCode campusCode,
            CareerCode careerCode,
            AreaCode areaCode,
            UserType userType,
            UserStatus status,
            AuthProvider provider,
            String providerId,
            Set<UserRole> roles,
            Instant createdAt,
            Instant updatedAt,
            Instant lastLoginAt
    ) {
        this.id = Objects.requireNonNull(id, "User id is required");
        this.firstName = requireText(firstName, "First name is required");
        this.lastName = requireText(lastName, "Last name is required");
        this.institutionalEmail = Objects.requireNonNull(institutionalEmail, "Institutional email is required");
        this.passwordHash = passwordHash;
        this.personalEmail = personalEmail;
        this.dni = dni;
        this.phone = phone;
        this.photoUrl = blankToNull(photoUrl);
        this.campusCode = campusCode;
        this.careerCode = careerCode;
        this.areaCode = areaCode;
        this.userType = Objects.requireNonNull(userType, "User type is required");
        this.status = Objects.requireNonNull(status, "User status is required");
        this.provider = Objects.requireNonNull(provider, "Auth provider is required");
        this.providerId = providerId;
        this.roles = new HashSet<>(Objects.requireNonNullElse(roles, Set.of()));
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
        this.lastLoginAt = lastLoginAt;
    }

    public static User create(
            UserId id,
            String firstName,
            String lastName,
            Email institutionalEmail,
            Email personalEmail,
            Dni dni,
            PhoneNumber phone,
            String photoUrl,
            CampusCode campusCode,
            CareerCode careerCode,
            AreaCode areaCode,
            UserType userType,
            UserStatus status,
            AuthProvider provider,
            Instant now
    ) {
        return new User(id, firstName, lastName, institutionalEmail, null, personalEmail, dni, phone, photoUrl, campusCode, careerCode, areaCode, userType, status, provider, null, Set.of(), now, now, null);
    }

    public User updateProfile(
            String firstName,
            String lastName,
            Email personalEmail,
            Dni dni,
            PhoneNumber phone,
            String photoUrl,
            CampusCode campusCode,
            CareerCode careerCode,
            AreaCode areaCode,
            UserType userType,
            Instant now
    ) {
        return new User(id, firstName, lastName, institutionalEmail, passwordHash, personalEmail, dni, phone, photoUrl, campusCode, careerCode, areaCode, userType, status, provider, providerId, roles, createdAt, now, lastLoginAt);
    }

    public User updatePersonalProfile(
            String firstName,
            String lastName,
            Email personalEmail,
            PhoneNumber phone,
            String photoUrl,
            Instant now
    ) {
        return new User(id, firstName, lastName, institutionalEmail, passwordHash, personalEmail, dni, phone,
                photoUrl, campusCode, careerCode, areaCode, userType, status, provider, providerId, roles,
                createdAt, now, lastLoginAt);
    }

    public User changeStatus(UserStatus nextStatus, Instant now) {
        if (nextStatus == UserStatus.PENDING) {
            throw new InvalidUserStatusException("Pending status is reserved for local account activation");
        }
        if (provider == AuthProvider.LOCAL && passwordHash == null && nextStatus == UserStatus.ACTIVE) {
            throw new InvalidUserStatusException("Local users cannot be activated before creating a password");
        }
        return new User(id, firstName, lastName, institutionalEmail, passwordHash, personalEmail, dni, phone, photoUrl, campusCode, careerCode, areaCode, userType, nextStatus, provider, providerId, roles, createdAt, now, lastLoginAt);
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public Set<String> permissionCodes() {
        Set<String> permissions = new HashSet<>();
        for (UserRole role : roles) {
            if (role.active()) {
                permissions.addAll(role.permissions());
            }
        }
        return permissions;
    }

    public void ensureCanRemoveRole(String roleCode) {
        String normalizedRoleCode = Objects.requireNonNull(roleCode, "Role code is required").trim().toUpperCase();
        boolean removesActiveRole = roles.stream()
                .anyMatch(role -> role.active() && role.code().equalsIgnoreCase(normalizedRoleCode));
        long activeRoleCount = roles.stream().filter(UserRole::active).count();

        if (status == UserStatus.ACTIVE && removesActiveRole && activeRoleCount <= 1) {
            throw new RoleAssignmentNotAllowedException("An active user must keep at least one active role");
        }
    }

    public UserId id() {
        return id;
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    public Email institutionalEmail() {
        return institutionalEmail;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Email personalEmail() {
        return personalEmail;
    }

    public Dni dni() {
        return dni;
    }

    public PhoneNumber phone() {
        return phone;
    }

    public String photoUrl() {
        return photoUrl;
    }

    public CampusCode campusCode() {
        return campusCode;
    }

    public CareerCode careerCode() {
        return careerCode;
    }

    public AreaCode areaCode() {
        return areaCode;
    }

    public UserType userType() {
        return userType;
    }

    public UserStatus status() {
        return status;
    }

    public AuthProvider provider() {
        return provider;
    }

    public String providerId() {
        return providerId;
    }

    public Set<UserRole> roles() {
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

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
