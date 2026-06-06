package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetProjectApplicationService implements GetProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;

    public GetProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectApplicationResult getById(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .map(ApplicationApplicationMapper::toResult)
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
    }
}
