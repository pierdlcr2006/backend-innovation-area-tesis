package com.tecsup.edu.pe.innovationarea.modules.users.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.InvalidUserStatusException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserStatusTransitionTest {

    @Test
    void doesNotAllowManualTransitionToPending() {
        User user = new User(
                new UserId(UUID.randomUUID()),
                "Local",
                "User",
                new Email("local@example.com"),
                "$2a$password",
                null,
                null,
                null,
                null,
                new CampusCode("LIMA"),
                null,
                null,
                UserType.STUDENT,
                UserStatus.ACTIVE,
                AuthProvider.LOCAL,
                null,
                Set.of(),
                Instant.parse("2026-06-30T20:00:00Z"),
                Instant.parse("2026-06-30T20:00:00Z"),
                null
        );

        assertThatThrownBy(() -> user.changeStatus(UserStatus.PENDING, Instant.parse("2026-06-30T20:05:00Z")))
                .isInstanceOf(InvalidUserStatusException.class)
                .hasMessageContaining("Pending status is reserved");
    }
}
