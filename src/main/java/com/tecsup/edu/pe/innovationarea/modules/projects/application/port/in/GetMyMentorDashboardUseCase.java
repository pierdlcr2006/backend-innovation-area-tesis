package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;

import java.util.UUID;

public interface GetMyMentorDashboardUseCase {
    MentorDashboardResult get(UUID mentorUserId);
}
