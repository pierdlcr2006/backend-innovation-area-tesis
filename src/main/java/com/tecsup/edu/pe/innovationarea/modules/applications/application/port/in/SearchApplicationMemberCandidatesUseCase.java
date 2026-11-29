package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchApplicationMemberCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;

public interface SearchApplicationMemberCandidatesUseCase {

    PagedResult<ApplicationMemberCandidateResult> search(SearchApplicationMemberCandidatesQuery query);
}
