package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RemoveProjectDocumentServiceTest {
    @Test
    void keepsDocumentUsedByDeliverableOrHistoricalEvaluation() {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID();
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addDocument("evidencia.pdf", "local://evidencia.pdf", "application/pdf", 100,
                ProjectDocumentType.EVIDENCE, new UserId(owner), now);
        UUID document = project.documents().getFirst().id().value();
        ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
        ProjectDeliverableRepositoryPort deliverables = mock(ProjectDeliverableRepositoryPort.class);
        ProjectDocumentStoragePort storage = mock(ProjectDocumentStoragePort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        ProjectAuditPort audit = mock(ProjectAuditPort.class);
        ProjectEventPublisherPort events = mock(ProjectEventPublisherPort.class);
        when(users.existsActiveById(owner)).thenReturn(true);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(deliverables.documentInUse(document)).thenReturn(true);
        var service = new RemoveProjectDocumentService(projects, deliverables, storage, users, audit, events,
                Clock.fixed(now, ZoneOffset.UTC));

        assertThatThrownBy(() -> service.removeDocument(new RemoveProjectDocumentCommand(
                project.id().value(), document, owner)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("vinculado");
        verify(projects, never()).save(any());
        verifyNoInteractions(storage);
    }
}
