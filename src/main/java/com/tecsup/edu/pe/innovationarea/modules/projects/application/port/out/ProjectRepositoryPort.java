package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;

import java.util.Optional;
import java.util.UUID;

public interface ProjectRepositoryPort {

    Optional<Project> findById(UUID id);

    Project save(Project project);

    PagedResult<Project> search(SearchProjectsQuery query);
}
