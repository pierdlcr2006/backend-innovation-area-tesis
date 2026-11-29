package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetMyReferralsService implements GetMyReferralsUseCase {
    private final ProjectApplicationQueryPort queryPort;

    public GetMyReferralsService(ProjectApplicationQueryPort queryPort) {
        this.queryPort = queryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectApplicationSummaryResult> get(GetMyReferralsQuery query) {
        return queryPort.findReferralsByTeacherUserId(new GetMyReferralsQuery(
                query.teacherUserId(), GetMyApplicationHistoryService.normalizeStatus(query.status()),
                query.page(), query.size()));
    }
}
