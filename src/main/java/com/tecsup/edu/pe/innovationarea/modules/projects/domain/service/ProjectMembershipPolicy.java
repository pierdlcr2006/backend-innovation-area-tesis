package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

public class ProjectMembershipPolicy {

    public void ensureOwnerCanBeRemoved(Project project, UserId userId) {
        if (project.hasActiveMember(userId, ProjectMemberRole.OWNER)) {
            throw new ProjectAccessDeniedException("Project owner cannot be removed from the team");
        }
    }
}
