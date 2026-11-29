package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetMyProjectApplicationService implements GetMyProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;

    public GetMyProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectApplicationResult getById(UUID applicationId, UUID actorId) {
        var application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
        application.ensureVisibleByParticipant(actorId);
        return ApplicationApplicationMapper.toResult(application);
    }
}
