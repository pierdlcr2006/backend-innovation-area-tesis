package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchChallengesQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;

public interface ChallengeQueryPort {

    PagedResult<ChallengeSummaryResult> search(SearchChallengesQuery query);
}
