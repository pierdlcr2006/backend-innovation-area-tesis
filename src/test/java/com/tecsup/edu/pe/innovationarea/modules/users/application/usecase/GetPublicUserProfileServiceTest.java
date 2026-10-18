package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetPublicUserProfileServiceTest {

    @Test
    void onlyActiveProfileIsVisible() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        when(repository.findById(userId)).thenReturn(Optional.of(user(userId, UserStatus.ACTIVE)));

        var result = new GetPublicUserProfileService(repository).getProfile(userId);

        assertThat(result.fullName()).isEqualTo("Ana Torres");
        assertThat(result.userType()).isEqualTo("STUDENT");
    }

    @Test
    void inactiveProfileIsNotExposed() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        when(repository.findById(userId)).thenReturn(Optional.of(user(userId, UserStatus.DISABLED)));

        assertThatThrownBy(() -> new GetPublicUserProfileService(repository).getProfile(userId))
                .isInstanceOf(UserNotFoundException.class);
    }

    private User user(UUID id, UserStatus status) {
        return User.create(new UserId(id), "Ana", "Torres", new Email("ana@tecsup.edu.pe"),
                null, null, null, null, null, null, null, UserType.STUDENT, status,
                AuthProvider.GOOGLE, Instant.parse("2026-10-17T10:00:00Z"));
    }
}
