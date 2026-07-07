package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchCallsForApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchCallsForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchCallsForApplicationsService implements SearchCallsForApplicationsUseCase {

    private final CallForApplicationsQueryPort callQueryPort;

    public SearchCallsForApplicationsService(CallForApplicationsQueryPort callQueryPort) {
        this.callQueryPort = callQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CallForApplicationsSummaryResult> search(SearchCallsForApplicationsQuery query) {
        return callQueryPort.search(query);
    }
}
