package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorDashboardUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
public class GetMyMentorDashboardService implements GetMyMentorDashboardUseCase {
    private static final Set<String> ACTIVE_STATUSES = Set.of("DRAFT", "SUBMITTED", "IN_REVIEW", "APPROVED", "INCUBATION");
    private final MentorProjectOverviewQueryPort queryPort;

    public GetMyMentorDashboardService(MentorProjectOverviewQueryPort queryPort) {
        this.queryPort = queryPort;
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
                upcoming, alerts, null, null, java.util.List.of("upcomingSessions", "pendingEvaluations"));
    }
}
