package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchProjectApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectApplicationQueryPort {

    PagedResult<ProjectApplicationSummaryResult> search(SearchProjectApplicationsQuery query);

    List<ProjectApplicationSummaryResult> findByApplicantUserId(UUID applicantUserId);

    PagedResult<ProjectApplicationSummaryResult> findHistoryByApplicantUserId(GetMyApplicationHistoryQuery query);

    PagedResult<ProjectApplicationSummaryResult> findReferralsByTeacherUserId(GetMyReferralsQuery query);

    Optional<ProjectApplicationSummaryResult> findByApplicantUserIdAndEventEditionId(UUID applicantUserId, UUID eventEditionId);
}
