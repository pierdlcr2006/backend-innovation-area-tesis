package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SubmitProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;

@Service
public class SubmitProjectApplicationService implements SubmitProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();
    private final Clock clock;
    private final ApplicationStatusNotificationPort notifications;

    public SubmitProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository, Clock clock, ApplicationStatusNotificationPort notifications) {
        this.applicationRepository = applicationRepository;
        this.clock = clock;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public ProjectApplicationResult submit(SubmitProjectApplicationCommand command) {
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        application.submit(command.actorId(), clock.instant(), lifecyclePolicy);
        var saved = applicationRepository.save(application);
        notifications.notifyReviewers(saved.id(), command.actorId(), saved.title(), false);
        return ApplicationApplicationMapper.toResult(saved);
    }
}
