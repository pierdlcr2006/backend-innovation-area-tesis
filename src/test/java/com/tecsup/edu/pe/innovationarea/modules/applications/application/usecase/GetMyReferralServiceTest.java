package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetMyReferralServiceTest {

    @Test
    void returnsDetailOnlyToAssignedTeacher() {
        UUID teacher = UUID.randomUUID();
        var application = referral(teacher);
        var repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        assertThat(new GetMyReferralService(repository).getById(application.id(), teacher).id())
                .isEqualTo(application.id());
        assertThatThrownBy(() -> new GetMyReferralService(repository).getById(application.id(), UUID.randomUUID()))
                .isInstanceOf(ProjectApplicationNotFoundException.class);
    }

    @Test
    void refusesOpenCallEvenWhenTeacherIsApplicant() {
        UUID teacher = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        var application = ProjectApplication.create("Propuesta", "Problema", "Solución", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null, "LIMA", "SOFTWARE",
                teacher, null, List.of(ApplicationMember.create(teacher, now)), teacher, now);
        var repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> new GetMyReferralService(repository).getById(application.id(), teacher))
                .isInstanceOf(ProjectApplicationNotFoundException.class);
    }

    private ProjectApplication referral(UUID teacher) {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID student = UUID.randomUUID();
        return ProjectApplication.create("Propuesta", "Problema", "Solución", "Impacto",
                ApplicationOriginType.TEACHER_REFERRAL, UUID.randomUUID(), null, null, null, "LIMA", "SOFTWARE",
                student, teacher, List.of(ApplicationMember.create(student, now)), teacher, now);
    }
}
