package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
public class GetMyReferralService implements GetMyReferralUseCase {
    private final ProjectApplicationRepositoryPort repository;

    public GetMyReferralService(ProjectApplicationRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectApplicationResult getById(UUID applicationId, UUID teacherUserId) {
        var application = repository.findById(applicationId)
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
        if (application.originType() != ApplicationOriginType.TEACHER_REFERRAL
                || !Objects.equals(application.teacherReferrerUserId(), teacherUserId)) {
            throw new ProjectApplicationNotFoundException(applicationId);
        }
        return ApplicationApplicationMapper.toResult(application);
    }
}
