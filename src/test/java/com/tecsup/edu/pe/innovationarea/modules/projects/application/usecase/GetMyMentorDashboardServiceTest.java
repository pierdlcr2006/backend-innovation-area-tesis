package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.Milestone;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.NextSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.PendingEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorDashboardCoverPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorSessionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDeliverableRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetMyMentorDashboardServiceTest {
    @Test
    void aggregatesOnlyOwnActiveProjectsAndScheduledSessions() {
        UUID mentor = UUID.randomUUID();
        UUID activeProject = UUID.randomUUID();
        var query = mock(MentorProjectOverviewQueryPort.class);
        var sessions = mock(MentorSessionRepositoryPort.class);
        var deliverables = mock(ProjectDeliverableRepositoryPort.class);
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        var covers = mock(MentorDashboardCoverPort.class);
        var now = Instant.parse("2026-10-20T10:00:00Z");
        when(sessions.countUpcomingForActiveMentor(mentor, now, now.plusSeconds(7 * 24 * 3600))).thenReturn(2);
        when(deliverables.countPendingForActiveMentor(mentor)).thenReturn(3);
        when(query.findActiveMentorships(mentor)).thenReturn(List.of(
                project(activeProject, "INCUBATION", 1, 2),
                project(UUID.randomUUID(), "COMPLETED", 0, 1)));
        var today = LocalDate.parse("2026-10-20");
        var upcoming = new Milestone(UUID.randomUUID(), activeProject, "Proyecto", "Demostración", today.plusDays(1));
        var overdue = new Milestone(UUID.randomUUID(), activeProject, "Proyecto", "Validación", today.minusDays(1));
        var next = new NextSession(UUID.randomUUID(), activeProject, "Proyecto", now.plusSeconds(1200), "ONLINE");
        var evaluation = new PendingEvaluation(UUID.randomUUID(), activeProject, "Proyecto", "Prototipo", now.minusSeconds(1200));
        when(query.findUpcomingMilestones(mentor, today, 5)).thenReturn(List.of(upcoming));
        when(query.findOldestOverdueMilestone(mentor, today)).thenReturn(Optional.of(overdue));
        when(sessions.findNextForActiveMentor(mentor, now)).thenReturn(Optional.of(next));
        when(deliverables.findOldestPendingForActiveMentor(mentor)).thenReturn(Optional.of(evaluation));

        var result = new GetMyMentorDashboardService(query, sessions, deliverables, assignments, covers,
                Clock.fixed(now, ZoneOffset.UTC)).get(mentor);

        assertThat(result.activeProjects()).isEqualTo(1);
        assertThat(result.upcomingDeliveries()).singleElement().satisfies(item ->
                assertThat(item.projectId()).isEqualTo(activeProject));
        assertThat(result.alerts()).singleElement().satisfies(item ->
                assertThat(item.overdueStages()).isEqualTo(2));
        assertThat(result.upcomingSessions()).isEqualTo(2);
        assertThat(result.pendingEvaluations()).isEqualTo(3);
        assertThat(result.unavailableMetrics()).isEmpty();
        assertThat(result.work().nextSession()).isEqualTo(next);
        assertThat(result.work().pendingEvaluation()).isEqualTo(evaluation);
        assertThat(result.work().pendingInvitation()).isNull();
        assertThat(result.work().overdueMilestone()).isEqualTo(overdue);
        assertThat(result.work().upcomingMilestones()).containsExactly(upcoming);
        verify(assignments).findOldestPendingByMentor(mentor);
    }

    private MentorProjectOverviewResult project(UUID id, String status, int upcoming, int overdue) {
        return new MentorProjectOverviewResult(id, "Proyecto", status, 50, 2, 1, overdue, upcoming,
                LocalDate.now().plusDays(2), "Feedback", Instant.now(), UUID.randomUUID(), "Equipo", Instant.now());
    }
}
