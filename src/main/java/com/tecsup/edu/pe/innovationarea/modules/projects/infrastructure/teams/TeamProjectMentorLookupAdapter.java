package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.teams;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorLookupPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TeamProjectMentorLookupAdapter implements TeamProjectMentorLookupPort {
    private final ProjectRepositoryPort projects;

    public TeamProjectMentorLookupAdapter(ProjectRepositoryPort projects) {
        this.projects = projects;
    }

    @Override
    public boolean isActiveMentor(UUID projectId, UUID teacherId) {
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> project.hasActiveMember(new UserId(teacherId), ProjectMemberRole.MENTOR))
                .orElse(false);
    }
}
