package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;

import java.util.UUID;
import java.util.Optional;

public interface GetMyMentorDashboardUseCase {
    MentorDashboardResult get(UUID mentorUserId);
    Optional<byte[]> cover(UUID projectId);
    Optional<byte[]> projectCover(UUID projectId);
    Optional<byte[]> emptyAgendaCover();
}
