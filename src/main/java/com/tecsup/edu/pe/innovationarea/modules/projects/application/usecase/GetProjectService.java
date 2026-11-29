package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import org.springframework.stereotype.Service;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetProjectService implements GetProjectUseCase {

    private final ProjectRepositoryPort projectRepository;

    private final UserLookupPort users;

    public GetProjectService(ProjectRepositoryPort projectRepository, UserLookupPort users) {
        this.users = users;
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResult getById(UUID projectId) {
        return projectRepository.findById(projectId)
                .map(project -> ProjectApplicationMapper.toResult(project, users.findMemberProfiles(
                        project.members().stream().filter(member -> member.active())
                                .map(member -> member.userId().value()).distinct().toList())))
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }
}
