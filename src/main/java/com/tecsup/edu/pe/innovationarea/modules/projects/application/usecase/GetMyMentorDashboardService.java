package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorDashboardUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorDashboardCoverPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorSessionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDeliverableRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class GetMyMentorDashboardService implements GetMyMentorDashboardUseCase {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final int UPCOMING_MILESTONES_LIMIT = 5;
    private static final Set<String> ACTIVE_STATUSES = Set.of("DRAFT", "SUBMITTED", "IN_REVIEW", "APPROVED", "INCUBATION");
    private final MentorProjectOverviewQueryPort queryPort;
    private final MentorSessionRepositoryPort sessions;
    private final ProjectDeliverableRepositoryPort deliverables;
    private final MentorAssignmentRepositoryPort assignments;
    private final MentorDashboardCoverPort covers;
    private final Clock clock;

    public GetMyMentorDashboardService(MentorProjectOverviewQueryPort queryPort,
                                       MentorSessionRepositoryPort sessions,
                                       ProjectDeliverableRepositoryPort deliverables,
                                       MentorAssignmentRepositoryPort assignments,
                                       MentorDashboardCoverPort covers, Clock clock) {
        this.queryPort = queryPort;
        this.sessions = sessions;
        this.deliverables = deliverables;
        this.assignments = assignments;
        this.covers = covers;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public MentorDashboardResult get(UUID mentorUserId) {
        var now = clock.instant();
        var today = LocalDate.ofInstant(now, LIMA);
        var projects = queryPort.findActiveMentorships(mentorUserId);
        var upcoming = projects.stream()
                .filter(project -> ACTIVE_STATUSES.contains(project.status()) && project.upcomingStages() > 0)
                .map(project -> new MentorDashboardResult.UpcomingDelivery(project.projectId(), project.projectName(),
                        project.nextDueDate(), project.upcomingStages()))
                .toList();
        var alerts = projects.stream()
                .filter(project -> ACTIVE_STATUSES.contains(project.status()) && project.overdueStages() > 0)
                .map(project -> new MentorDashboardResult.OverdueAlert(project.projectId(), project.projectName(),
                        project.overdueStages()))
                .toList();
        var work = new MentorDashboardWorkResult(
                sessions.findNextForActiveMentor(mentorUserId, now).orElse(null),
                deliverables.findOldestPendingForActiveMentor(mentorUserId).orElse(null),
                assignments.findOldestPendingByMentor(mentorUserId)
                        .map(item -> new MentorDashboardWorkResult.PendingInvitation(item.id(), item.projectName()))
                        .orElse(null),
                queryPort.findOldestOverdueMilestone(mentorUserId, today).orElse(null),
                queryPort.findUpcomingMilestones(mentorUserId, today, UPCOMING_MILESTONES_LIMIT));
        return new MentorDashboardResult((int) projects.stream().filter(project -> ACTIVE_STATUSES.contains(project.status())).count(),
                upcoming, alerts, sessions.countUpcomingForActiveMentor(mentorUserId, now, now.plus(7, ChronoUnit.DAYS)),
                deliverables.countPendingForActiveMentor(mentorUserId), List.of(), work);
    }

    @Override
    public Optional<byte[]> cover(UUID projectId) {
        return covers.read(projectId);
    }

    @Override
    public Optional<byte[]> projectCover(UUID projectId) {
        return covers.readProject(projectId);
    }

    @Override
    public Optional<byte[]> emptyAgendaCover() {
        return covers.readAgenda();
    }
}
