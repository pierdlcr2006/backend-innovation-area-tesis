package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UploadApplicationDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UploadApplicationDocumentServiceTest {

    private static final Instant NOW = Instant.parse("2026-09-26T20:00:00Z");

    @Test
    void uploadsValidatedAnnexToOwnedEditableApplication() {
        UUID actorId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationDocumentStoragePort storage = mock(ApplicationDocumentStoragePort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(storage.store(any())).thenReturn(new ApplicationDocumentStorageResult(
                "anexo.xlsx", "https://files/anexo.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 3));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new UploadApplicationDocumentService(repository, storage, Clock.fixed(NOW, ZoneOffset.UTC));

        var result = service.upload(new UploadApplicationDocumentCommand(application.id(), "anexo.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 3,
                new ByteArrayInputStream(new byte[]{1, 2, 3}), "ANNEX", actorId));

        assertThat(result.documents()).hasSize(2);
        assertThat(result.documents().getLast().documentType()).isEqualTo("ANNEX");
    }

    @Test
    void doesNotAllowReplacingInitialProposalThroughAdditionalDocumentsEndpoint() {
        UUID actorId = UUID.randomUUID();
        var application = submittedApplication(actorId);
        var repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        var service = new UploadApplicationDocumentService(repository,
                mock(ApplicationDocumentStoragePort.class), Clock.fixed(NOW, ZoneOffset.UTC));

        assertThatThrownBy(() -> service.upload(new UploadApplicationDocumentCommand(application.id(),
                "propuesta.pdf", "application/pdf", 1, new ByteArrayInputStream(new byte[]{1}),
                "PROPOSAL", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_PROPOSAL_REPLACEMENT_NOT_ALLOWED");
    }

    private ProjectApplication submittedApplication(UUID actorId) {
        ProjectApplication application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null,
                "LIMA", "SOFTWARE", actorId, null,
                List.of(ApplicationMember.create(actorId, NOW)), actorId, NOW);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, actorId, NOW);
        application.sendOnCreate(actorId, NOW, new ApplicationLifecyclePolicy());
        return application;
    }
}
