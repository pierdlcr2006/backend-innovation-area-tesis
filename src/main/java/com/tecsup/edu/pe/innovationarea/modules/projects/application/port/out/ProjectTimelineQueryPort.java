package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;

import java.util.List;
import java.util.UUID;

public interface ProjectTimelineQueryPort {

    List<ProjectTimelineEventResult> listByProjectId(UUID projectId);
}
