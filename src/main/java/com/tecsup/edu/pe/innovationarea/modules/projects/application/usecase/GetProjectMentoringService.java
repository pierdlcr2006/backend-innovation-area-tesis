package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectMentoringResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectMentoringUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.UUID;

@Service
public class GetProjectMentoringService implements GetProjectMentoringUseCase {

    private final ProjectRepositoryPort projects;

    public GetProjectMentoringService(ProjectRepositoryPort projects) {
        this.projects = projects;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectMentoringResult get(UUID projectId) {
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        var result = ProjectApplicationMapper.toResult(project);
        return new ProjectMentoringResult(projectId, result.name(), result.status(),
                result.members().stream().filter(member -> member.active() && "MENTOR".equals(member.role())).toList(),
                result.stages().stream().sorted(Comparator.comparingInt(stage -> stage.orderIndex())).toList(),
                result.comments().stream().filter(comment -> "MENTOR_FEEDBACK".equals(comment.kind()))
                        .sorted(Comparator.comparing(comment -> comment.createdAt())).toList(),
                result.updatedAt());
    }
}
