package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchApplicationMemberCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchApplicationMemberCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationMemberCandidateQueryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchApplicationMemberCandidatesService implements SearchApplicationMemberCandidatesUseCase {

    private final ApplicationEventLookupPort eventLookup;
    private final ApplicationMemberCandidateQueryPort candidateQueryPort;

    public SearchApplicationMemberCandidatesService(ApplicationEventLookupPort eventLookup,
                                                   ApplicationMemberCandidateQueryPort candidateQueryPort) {
        this.eventLookup = eventLookup;
        this.candidateQueryPort = candidateQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ApplicationMemberCandidateResult> search(SearchApplicationMemberCandidatesQuery query) {
        if (query.editionId() == null) {
            throw new BusinessException("APPLICATION_EVENT_EDITION_REQUIRED", "Application member candidates require an event edition");
        }
        eventLookup.findOpenEditionEventType(query.editionId()).orElseThrow(() ->
                new BusinessException("APPLICATION_EVENT_EDITION_NOT_FOUND", "Event edition does not exist or is not open"));
        return candidateQueryPort.search(query);
    }
}
