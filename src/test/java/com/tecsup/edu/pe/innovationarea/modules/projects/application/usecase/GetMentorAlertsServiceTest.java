package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertDeliveryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertQueryPort;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GetMentorAlertsServiceTest {
    private final UUID mentor = UUID.randomUUID();
    private final UUID project = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-10-20T15:00:00Z");
    private final MentorAlertQueryPort query = mock(MentorAlertQueryPort.class);
    private final MentorAlertDeliveryPort delivery = mock(MentorAlertDeliveryPort.class);
    private final GetMentorAlertsService service = new GetMentorAlertsService(query, delivery,
            Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void prioritizesOverdueBeforeNoProgressAndNoFeedback() {
        when(query.findByMentor(mentor)).thenReturn(List.of(new MentorAlertCandidate(mentor, project, "Proyecto",
                LocalDate.parse("2026-10-15"), now.minusSeconds(9 * 86400L), null,
                now.minusSeconds(20 * 86400L))));

        var alerts = service.get(mentor);

        assertThat(alerts).extracting(MentorAlertResult::type).containsExactly(
                MentorAlertResult.Type.OVERDUE_STAGE, MentorAlertResult.Type.NO_PROGRESS,
                MentorAlertResult.Type.NO_FEEDBACK);
        assertThat(alerts).extracting(MentorAlertResult::days).containsExactly(5, 9, 20);
        assertThat(alerts).extracting(MentorAlertResult::projectId).containsOnly(project);
    }

    @Test
    void dailyJobSendsOnlyOnePriorityAlertPerProject() {
        when(query.findActiveMentorIds()).thenReturn(List.of(mentor));
        when(query.findByMentor(mentor)).thenReturn(List.of(new MentorAlertCandidate(mentor, project, "Proyecto",
                LocalDate.parse("2026-10-15"), now.minusSeconds(9 * 86400L), null,
                now.minusSeconds(20 * 86400L))));

        service.notifyAllMentors();

        verify(delivery).sendOnce(eq(mentor), argThat(alert -> alert.type() == MentorAlertResult.Type.OVERDUE_STAGE),
                eq(LocalDate.parse("2026-10-20")));
        verifyNoMoreInteractions(delivery);
    }
}
