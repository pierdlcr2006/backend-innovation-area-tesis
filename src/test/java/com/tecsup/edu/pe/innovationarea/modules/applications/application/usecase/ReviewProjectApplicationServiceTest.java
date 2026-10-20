package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ReviewProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReviewProjectApplicationServiceTest {

    @Test
    void notifiesBothApplicantAndTeacherReferrerWithoutDuplicates() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UUID student = UUID.randomUUID();
        UUID teacher = UUID.randomUUID();
        var application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.TEACHER_REFERRAL, UUID.randomUUID(), null, null, null,
                "LIMA", "SOFTWARE", student, teacher,
                List.of(ApplicationMember.create(student, now)), teacher, now);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, teacher, now);
        application.sendOnCreate(teacher, now, new ApplicationLifecyclePolicy());
        var repository = mock(ProjectApplicationRepositoryPort.class);
        var notification = mock(ApplicationStatusNotificationPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        new ReviewProjectApplicationService(repository, notification, Clock.fixed(now.plusSeconds(10), ZoneOffset.UTC))
                .review(new ReviewProjectApplicationCommand(application.id(), "OBSERVED", null,
                        "Adjunta el sustento", UUID.randomUUID()));

        verify(notification).notifyRecipient(application.id(), student, "Propuesta", "OBSERVED", "Adjunta el sustento");
        verify(notification).notifyRecipient(application.id(), teacher, "Propuesta", "OBSERVED", "Adjunta el sustento");
    }

    @Test
    void recordsObservationAndPublishesApplicantNotification() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UUID applicantId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        ProjectApplication application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null,
                "LIMA", "SOFTWARE", applicantId, null,
                List.of(ApplicationMember.create(applicantId, now)), applicantId, now);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, applicantId, now);
        application.sendOnCreate(applicantId, now, new ApplicationLifecyclePolicy());
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationStatusNotificationPort notification = mock(ApplicationStatusNotificationPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new ReviewProjectApplicationService(repository, notification,
                Clock.fixed(now.plusSeconds(10), ZoneOffset.UTC));

        var result = service.review(new ReviewProjectApplicationCommand(application.id(), "OBSERVED", null,
                "Adjunta el sustento", reviewerId));

        assertThat(result.status()).isEqualTo("OBSERVED");
        assertThat(result.reviews()).singleElement().satisfies(review -> {
            assertThat(review.decision()).isEqualTo("OBSERVED");
            assertThat(review.comments()).isEqualTo("Adjunta el sustento");
        });
        verify(notification).notifyRecipient(application.id(), applicantId, "Propuesta", "OBSERVED",
                "Adjunta el sustento");
    }
}
