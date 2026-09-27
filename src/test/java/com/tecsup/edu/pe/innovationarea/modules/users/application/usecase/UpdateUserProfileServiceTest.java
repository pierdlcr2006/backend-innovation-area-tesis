package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateMyProfileCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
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
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateUserProfileServiceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-15T14:30:00Z");
    private static final Instant NOW = Instant.parse("2026-09-26T23:45:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void updatesOnlyEditablePersonalFieldsAndPreservesInstitutionalData() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        UserAuditPort audit = mock(UserAuditPort.class);
        when(repository.findById(userId)).thenReturn(Optional.of(user(userId)));
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new UpdateUserProfileService(repository, audit, CLOCK);

        var result = service.updateProfile(new UpdateMyProfileCommand(
                userId,
                "  Pierina  ",
                "  De la Cruz Ramos ",
                "  PIERINA.PERSONAL@GMAIL.COM ",
                "912345678",
                "  https://cdn.tecsup.edu.pe/perfiles/pierina.jpg  "
        ));

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(repository).save(savedUser.capture());
        User updated = savedUser.getValue();
        assertThat(updated.firstName()).isEqualTo("Pierina");
        assertThat(updated.lastName()).isEqualTo("De la Cruz Ramos");
        assertThat(updated.personalEmail().value()).isEqualTo("pierina.personal@gmail.com");
        assertThat(updated.phone().value()).isEqualTo("912345678");
        assertThat(updated.photoUrl()).isEqualTo("https://cdn.tecsup.edu.pe/perfiles/pierina.jpg");
        assertThat(updated.institutionalEmail().value()).isEqualTo("piero@tecsup.edu.pe");
        assertThat(updated.dni().value()).isEqualTo("12345678");
        assertThat(updated.campusCode().value()).isEqualTo("LIMA");
        assertThat(updated.careerCode().value()).isEqualTo("SOFTWARE");
        assertThat(updated.areaCode().value()).isEqualTo("INNOVATION");
        assertThat(updated.userType()).isEqualTo(UserType.STUDENT);
        assertThat(updated.status()).isEqualTo(UserStatus.ACTIVE);
        assertThat(updated.roles()).extracting(UserRole::code).containsExactly("STUDENT");
        assertThat(updated.updatedAt()).isEqualTo(NOW);
        assertThat(result.fullName()).isEqualTo("Pierina De la Cruz Ramos");
        verify(audit).recordUserUpdated(userId, userId);
    }

    @Test
    void allowsRemovingOptionalContactFields() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        when(repository.findById(userId)).thenReturn(Optional.of(user(userId)));
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new UpdateUserProfileService(repository, mock(UserAuditPort.class), CLOCK);

        var result = service.updateProfile(new UpdateMyProfileCommand(
                userId, "Piero", "De la Cruz", "", "", ""
        ));

        assertThat(result.personalEmail()).isNull();
        assertThat(result.phone()).isNull();
        assertThat(result.photoUrl()).isNull();
    }

    @Test
    void failsWithoutWritingWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort repository = mock(UserRepositoryPort.class);
        UserAuditPort audit = mock(UserAuditPort.class);
        when(repository.findById(userId)).thenReturn(Optional.empty());
        var service = new UpdateUserProfileService(repository, audit, CLOCK);

        assertThatThrownBy(() -> service.updateProfile(new UpdateMyProfileCommand(
                userId, "Piero", "De la Cruz", null, null, null
        ))).isInstanceOf(UserNotFoundException.class);

        verify(repository, never()).save(any());
        verify(audit, never()).recordUserUpdated(any(), any());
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
                CREATED_AT,
                null
        );
    }
}
