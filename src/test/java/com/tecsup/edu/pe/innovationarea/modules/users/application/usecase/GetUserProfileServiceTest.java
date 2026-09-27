package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserRole;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.AreaCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetUserProfileServiceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-15T14:30:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-09-20T10:00:00Z");
    private static final Instant LAST_LOGIN_AT = Instant.parse("2026-09-26T22:10:00Z");

    @Test
    void returnsEnrichedProfileForAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        when(repository.findById(userId)).thenReturn(Optional.of(user(userId)));

        var result = new GetUserProfileService(repository).getProfile(userId);

        assertThat(result.id()).isEqualTo(userId.toString());
        assertThat(result.fullName()).isEqualTo("Piero De la Cruz");
        assertThat(result.provider()).isEqualTo("GOOGLE");
        assertThat(result.roles()).extracting("code").containsExactly("STUDENT");
        assertThat(result.permissions()).containsExactlyInAnyOrder("APPLICATION_CREATE", "APPLICATION_READ_OWN");
        assertThat(result.createdAt()).isEqualTo(CREATED_AT);
        assertThat(result.updatedAt()).isEqualTo(UPDATED_AT);
        assertThat(result.lastLoginAt()).isEqualTo(LAST_LOGIN_AT);
    }

    @Test
    void failsWhenAuthenticatedUserNoLongerExists() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new GetUserProfileService(repository).getProfile(userId))
                .isInstanceOf(UserNotFoundException.class);
    }

    private User user(UUID userId) {
        var role = new UserRole(UUID.randomUUID(), "STUDENT", "Estudiante", true,
                Set.of("APPLICATION_CREATE", "APPLICATION_READ_OWN"));
        return new User(
                new UserId(userId),
                "Piero",
                "De la Cruz",
                new Email("piero@tecsup.edu.pe"),
                null,
                new Email("piero.personal@gmail.com"),
                new Dni("12345678"),
                new PhoneNumber("987654321"),
                "https://cdn.tecsup.edu.pe/perfiles/piero.jpg",
                new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"),
                new AreaCode("INNOVATION"),
                UserType.STUDENT,
                UserStatus.ACTIVE,
                AuthProvider.GOOGLE,
                "google-id",
                Set.of(role),
                CREATED_AT,
                UPDATED_AT,
                LAST_LOGIN_AT
        );
    }
}
