package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.mapper.ApplicationPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.repository.SpringDataProjectApplicationRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class ProjectApplicationPersistenceAdapter implements ProjectApplicationRepositoryPort {

    private final SpringDataProjectApplicationRepository applicationRepository;

    public ProjectApplicationPersistenceAdapter(SpringDataProjectApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Override
    public Optional<ProjectApplication> findById(UUID id) {
        return applicationRepository.findById(id).map(ApplicationPersistenceMapper::toDomain);
    }

    @Override
    public List<ProjectApplication> findByApplicantUserId(UUID applicantUserId) {
        return applicationRepository.findAllByApplicantUserIdOrderByCreatedAtDesc(applicantUserId).stream()
                .map(ApplicationPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByApplicantUserIdAndEventEditionIdAndStatuses(UUID applicantUserId, UUID eventEditionId, Set<String> statuses) {
        return applicationRepository.existsByApplicantUserIdAndEventEditionIdAndStatusIn(applicantUserId, eventEditionId, statuses);
    }

    @Override
    public ProjectApplication save(ProjectApplication application) {
        return ApplicationPersistenceMapper.toDomain(applicationRepository.save(ApplicationPersistenceMapper.toEntity(application)));
    }
}
