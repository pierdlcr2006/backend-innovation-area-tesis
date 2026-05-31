package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectTeamCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTeamCandidateResult;

public interface ProjectTeamCandidateQueryPort {

    PagedResult<ProjectTeamCandidateResult> search(SearchProjectTeamCandidatesQuery query);
}
