package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetMyProjectApplicationServiceTest {

    @Test
    void returnsDetailToItsApplicant() {
        UUID applicantId = UUID.randomUUID();
        ProjectApplication application = application(applicantId);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        var result = new GetMyProjectApplicationService(repository).getById(application.id(), applicantId);

        assertThat(result.id()).isEqualTo(application.id());
        assertThat(result.applicantUserId()).isEqualTo(applicantId);
    }

    @Test
    void rejectsAUserWhoDoesNotOwnTheApplication() {
        ProjectApplication application = application(UUID.randomUUID());
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> new GetMyProjectApplicationService(repository)
                .getById(application.id(), UUID.randomUUID()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_FORBIDDEN");
    }

    private ProjectApplication application(UUID applicantId) {
        Instant now = Instant.parse("2026-09-26T20:00:00Z");
        return ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null,
                null, "LIMA", "SOFTWARE", applicantId, null,
                List.of(ApplicationMember.create(applicantId, now)), applicantId, now);
    }
}
