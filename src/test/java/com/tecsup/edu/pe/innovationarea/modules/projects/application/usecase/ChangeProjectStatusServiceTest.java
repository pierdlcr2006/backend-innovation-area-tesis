package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ChangeProjectStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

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
import static org.mockito.Mockito.when;

class ChangeProjectStatusServiceTest {

    private final UUID ownerId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-10-17T10:00:00Z");
    private final Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
            new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
            new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(ownerId), now);
    private final ProjectRepositoryPort repository = mock(ProjectRepositoryPort.class);
    private final UserLookupPort users = mock(UserLookupPort.class);
    private final ChangeProjectStatusService service = new ChangeProjectStatusService(repository, users,
            mock(ProjectAuditPort.class), mock(ProjectEventPublisherPort.class), Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void onlyOwnerCanSubmit() {
        when(users.existsActiveById(any())).thenReturn(true);
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThatThrownBy(() -> service.changeStatus(new ChangeProjectStatusCommand(project.id().value(),
                "SUBMITTED", null, UUID.randomUUID()))).isInstanceOf(ProjectAccessDeniedException.class);
        assertThat(service.changeStatus(new ChangeProjectStatusCommand(project.id().value(),
                "SUBMITTED", null, ownerId)).status()).isEqualTo(ProjectStatus.SUBMITTED.name());
    }

    @Test
    void rejectionRequiresExplanation() {
        when(users.existsActiveById(any())).thenReturn(true);
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        project.changeStatus(ProjectStatus.SUBMITTED, null, new UserId(ownerId), now);
        project.changeStatus(ProjectStatus.IN_REVIEW, null, new UserId(ownerId), now);

        assertThatThrownBy(() -> service.changeStatus(new ChangeProjectStatusCommand(project.id().value(),
                "REJECTED", " ", UUID.randomUUID()))).isInstanceOf(BusinessException.class);
    }
}
