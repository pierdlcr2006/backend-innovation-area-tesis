package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorDashboardUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorSessionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDeliverableRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Service
public class GetMyMentorDashboardService implements GetMyMentorDashboardUseCase {
    private static final Set<String> ACTIVE_STATUSES = Set.of("DRAFT", "SUBMITTED", "IN_REVIEW", "APPROVED", "INCUBATION");
    private final MentorProjectOverviewQueryPort queryPort;
    private final MentorSessionRepositoryPort sessions;
    private final ProjectDeliverableRepositoryPort deliverables;
    private final Clock clock;

    public GetMyMentorDashboardService(MentorProjectOverviewQueryPort queryPort,
                                       MentorSessionRepositoryPort sessions,
                                       ProjectDeliverableRepositoryPort deliverables, Clock clock) {
        this.queryPort = queryPort;
        this.sessions = sessions;
        this.deliverables = deliverables;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public MentorDashboardResult get(UUID mentorUserId) {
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
        return new MentorDashboardResult((int) projects.stream().filter(project -> ACTIVE_STATUSES.contains(project.status())).count(),
                upcoming, alerts, sessions.countUpcomingForActiveMentor(mentorUserId, clock.instant(),
                        clock.instant().plus(7, ChronoUnit.DAYS)),
                deliverables.countPendingForActiveMentor(mentorUserId), java.util.List.of());
    }
}
