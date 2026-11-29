package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchEventEditionsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;

public interface EventEditionQueryPort {

    PagedResult<EventEditionSummaryResult> search(SearchEventEditionsQuery query);
}
