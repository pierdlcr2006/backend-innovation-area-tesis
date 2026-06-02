package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchEventEditionsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchEventEditionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchEventEditionsService implements SearchEventEditionsUseCase {

    private final EventEditionQueryPort eventEditionQueryPort;

    public SearchEventEditionsService(EventEditionQueryPort eventEditionQueryPort) {
        this.eventEditionQueryPort = eventEditionQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<EventEditionSummaryResult> search(SearchEventEditionsQuery query) {
        return eventEditionQueryPort.search(query);
    }
}
