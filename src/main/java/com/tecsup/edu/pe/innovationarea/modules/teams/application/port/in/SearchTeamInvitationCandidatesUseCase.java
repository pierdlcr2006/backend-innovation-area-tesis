package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamInvitationCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationCandidateResult;

public interface SearchTeamInvitationCandidatesUseCase {

    PagedResult<TeamInvitationCandidateResult> search(SearchTeamInvitationCandidatesQuery query);
}
