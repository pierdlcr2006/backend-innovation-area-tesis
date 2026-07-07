package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchCallsForApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;

public interface SearchCallsForApplicationsUseCase {

    PagedResult<CallForApplicationsSummaryResult> search(SearchCallsForApplicationsQuery query);
}
