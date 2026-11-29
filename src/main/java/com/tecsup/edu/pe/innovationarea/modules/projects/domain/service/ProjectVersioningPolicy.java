package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectVersion;

public class ProjectVersioningPolicy {

    public ProjectVersion next(ProjectVersion version) {
        return version.next();
    }
}
