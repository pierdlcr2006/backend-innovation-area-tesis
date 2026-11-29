package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectTeamCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTeamCandidateResult;

public interface SearchProjectTeamCandidatesUseCase {

    PagedResult<ProjectTeamCandidateResult> search(SearchProjectTeamCandidatesQuery query);
}
