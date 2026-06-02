package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchEventEditionsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;

public interface SearchEventEditionsUseCase {

    PagedResult<EventEditionSummaryResult> search(SearchEventEditionsQuery query);
}
