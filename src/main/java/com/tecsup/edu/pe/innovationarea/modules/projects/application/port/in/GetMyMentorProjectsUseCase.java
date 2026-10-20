package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;

import java.util.List;
import java.util.UUID;

public interface GetMyMentorProjectsUseCase {
    List<MentorProjectOverviewResult> get(UUID mentorUserId);
}
