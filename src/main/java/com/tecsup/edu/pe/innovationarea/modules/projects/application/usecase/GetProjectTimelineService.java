package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectTimelineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GetProjectTimelineService implements GetProjectTimelineUseCase {

    private final ProjectRepositoryPort projectRepository;

    public GetProjectTimelineService(ProjectRepositoryPort projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTimelineEventResult> getTimeline(UUID projectId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        return ProjectApplicationMapper.toResult(project)
                .timeline()
                .stream()
                .sorted(Comparator.comparing(ProjectTimelineEventResult::occurredAt).reversed())
                .toList();
    }
}
