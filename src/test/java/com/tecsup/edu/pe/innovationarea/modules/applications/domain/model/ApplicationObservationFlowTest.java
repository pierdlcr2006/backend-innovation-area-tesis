package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationObservationFlowTest {

    private static final Instant CREATED = Instant.parse("2026-10-17T10:00:00Z");
    private final ApplicationLifecyclePolicy lifecycle = new ApplicationLifecyclePolicy();

    @Test
    void observesRequiresCorrectionAndResubmitsKeepingReviewHistory() {
        UUID applicantId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        ProjectApplication application = submitted(applicantId);
        Instant observedAt = CREATED.plusSeconds(60);

        application.observe(reviewerId, "Completa la evidencia", observedAt, lifecycle);

        assertThat(application.status()).isEqualTo(ApplicationStatus.OBSERVED);
        assertThat(application.reviews()).hasSize(1);
        assertThat(application.reviews().getFirst().comments()).isEqualTo("Completa la evidencia");
        assertThatThrownBy(() -> application.resubmit(applicantId, observedAt.plusSeconds(10), lifecycle))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_CORRECTION_REQUIRED");

        application.updateProposal("Propuesta corregida", "Problema", "Nueva solucion", "Impacto",
                "LIMA", "SOFTWARE", List.copyOf(application.members()), applicantId, observedAt.plusSeconds(20));
        application.resubmit(applicantId, observedAt.plusSeconds(30), lifecycle);

        assertThat(application.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(application.submittedAt()).isEqualTo(observedAt.plusSeconds(30));
        assertThat(application.reviews()).hasSize(1);
    }

    @Test
    void observationRequiresCommentAndValidTransition() {
        UUID applicantId = UUID.randomUUID();
        ProjectApplication application = submitted(applicantId);

        assertThatThrownBy(() -> application.observe(UUID.randomUUID(), " ", CREATED.plusSeconds(1), lifecycle))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_OBSERVATION_REQUIRED");
        application.observe(UUID.randomUUID(), "Corrige el documento", CREATED.plusSeconds(2), lifecycle);
        assertThatThrownBy(() -> application.observe(UUID.randomUUID(), "Otra observacion", CREATED.plusSeconds(3), lifecycle))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_INVALID_STATUS_TRANSITION");
    }

    private ProjectApplication submitted(UUID applicantId) {
        ProjectApplication application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null,
                "LIMA", "SOFTWARE", applicantId, null,
                List.of(ApplicationMember.create(applicantId, CREATED)), applicantId, CREATED);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, applicantId, CREATED);
        application.sendOnCreate(applicantId, CREATED, lifecycle);
        return application;
    }
}
