package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;

import java.util.List;
import java.util.UUID;

public interface GetMyMentorProjectsUseCase {
    List<MentorProjectOverviewResult> get(UUID mentorUserId);
    PagedResult<MentorProjectOverviewResult> page(UUID mentorUserId, String query, ProjectStatus status, int page, int size);
}
