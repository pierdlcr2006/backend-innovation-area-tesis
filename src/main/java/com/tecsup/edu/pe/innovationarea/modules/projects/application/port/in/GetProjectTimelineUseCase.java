package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;

import java.util.List;
import java.util.UUID;

public interface GetProjectTimelineUseCase {

    List<ProjectTimelineEventResult> getTimeline(UUID projectId);
}
