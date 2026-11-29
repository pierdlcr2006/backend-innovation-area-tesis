package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchChallengesQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchChallengesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchChallengesService implements SearchChallengesUseCase {

    private final ChallengeQueryPort challengeQueryPort;

    public SearchChallengesService(ChallengeQueryPort challengeQueryPort) {
        this.challengeQueryPort = challengeQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ChallengeSummaryResult> search(SearchChallengesQuery query) {
        return challengeQueryPort.search(query);
    }
}
