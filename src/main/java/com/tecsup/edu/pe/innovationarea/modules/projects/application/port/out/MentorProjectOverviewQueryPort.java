package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.Milestone;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MentorProjectOverviewQueryPort {
    List<MentorProjectOverviewResult> findActiveMentorships(UUID mentorUserId);
    Optional<Milestone> findOldestOverdueMilestone(UUID mentorUserId, LocalDate today);
    List<Milestone> findUpcomingMilestones(UUID mentorUserId, LocalDate today, int limit);
}
