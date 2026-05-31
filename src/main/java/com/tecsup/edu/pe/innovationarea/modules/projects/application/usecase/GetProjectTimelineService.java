package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectTimelineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectTimelineQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GetProjectTimelineService implements GetProjectTimelineUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final ProjectTimelineQueryPort timelineQueryPort;

    public GetProjectTimelineService(ProjectRepositoryPort projectRepository, ProjectTimelineQueryPort timelineQueryPort) {
        this.projectRepository = projectRepository;
        this.timelineQueryPort = timelineQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTimelineEventResult> getTimeline(UUID projectId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (project.deleted()) {
            throw new ProjectNotFoundException(projectId);
        }
        return timelineQueryPort.listByProjectId(projectId);
    }
}
