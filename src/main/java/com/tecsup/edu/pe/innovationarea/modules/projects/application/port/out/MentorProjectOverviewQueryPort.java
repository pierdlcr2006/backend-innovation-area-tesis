package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;

import java.util.List;
import java.util.UUID;

public interface MentorProjectOverviewQueryPort {
    List<MentorProjectOverviewResult> findActiveMentorships(UUID mentorUserId);
}
