package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ReviewProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReviewProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ReviewProjectApplicationService implements ReviewProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();
    private final Clock clock;

    public ReviewProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository, Clock clock) {
        this.applicationRepository = applicationRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult review(ReviewProjectApplicationCommand command) {
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        ApplicationStatus decision = ApplicationUseCaseSupport.parseDecision(command.decision());
        var now = clock.instant();
        switch (decision) {
            case UNDER_REVIEW -> application.markUnderReview(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case PRE_SELECTED -> application.preselect(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case ACCEPTED -> application.accept(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case REJECTED -> application.reject(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            default -> throw new IllegalStateException("Unsupported review decision: " + decision);
        }
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
