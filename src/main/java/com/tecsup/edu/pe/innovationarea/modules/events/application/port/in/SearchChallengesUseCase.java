package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchChallengesQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;

public interface SearchChallengesUseCase {

    PagedResult<ChallengeSummaryResult> search(SearchChallengesQuery query);
}
