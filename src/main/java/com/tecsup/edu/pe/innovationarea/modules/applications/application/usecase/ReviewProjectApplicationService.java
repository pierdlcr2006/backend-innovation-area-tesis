package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ReviewProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReviewProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Clock;

@Service
public class ReviewProjectApplicationService implements ReviewProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationStatusNotificationPort notificationPort;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();
    private final Clock clock;

    public ReviewProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
                                           ApplicationStatusNotificationPort notificationPort, Clock clock) {
        this.applicationRepository = applicationRepository;
        this.notificationPort = notificationPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult review(ReviewProjectApplicationCommand command) {
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        ApplicationStatus decision = ApplicationUseCaseSupport.parseDecision(command.decision());
        if (decision == ApplicationStatus.OBSERVED && command.score() != null) {
            throw new BusinessException("APPLICATION_OBSERVATION_SCORE_NOT_ALLOWED",
                    "Una observacion no puede incluir puntaje");
        }
        var now = clock.instant();
        switch (decision) {
            case UNDER_REVIEW -> application.markUnderReview(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case OBSERVED -> application.observe(command.actorId(), command.comments(), now, lifecyclePolicy);
            case PRE_SELECTED -> application.preselect(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case ACCEPTED -> application.accept(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            case REJECTED -> application.reject(command.actorId(), command.comments(), command.score(), now, lifecyclePolicy);
            default -> throw new IllegalStateException("Unsupported review decision: " + decision);
        }
        var saved = applicationRepository.save(application);
        String comment = decision == ApplicationStatus.OBSERVED ? command.comments() : null;
        notificationPort.notifyRecipient(saved.id(), saved.applicantUserId(), saved.title(), saved.status().name(), comment);
        if (saved.teacherReferrerUserId() != null && !saved.teacherReferrerUserId().equals(saved.applicantUserId())) {
            notificationPort.notifyRecipient(saved.id(), saved.teacherReferrerUserId(), saved.title(), saved.status().name(), comment);
        }
        return ApplicationApplicationMapper.toResult(saved);
    }
}
