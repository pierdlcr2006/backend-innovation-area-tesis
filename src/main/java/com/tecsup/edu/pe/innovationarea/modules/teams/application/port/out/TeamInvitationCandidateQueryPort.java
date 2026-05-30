package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamInvitationCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationCandidateResult;

public interface TeamInvitationCandidateQueryPort {

    PagedResult<TeamInvitationCandidateResult> search(SearchTeamInvitationCandidatesQuery query);
}
