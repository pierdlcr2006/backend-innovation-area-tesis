package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchApplicationMemberCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;

public interface ApplicationMemberCandidateQueryPort {

    PagedResult<ApplicationMemberCandidateResult> search(SearchApplicationMemberCandidatesQuery query);
}
