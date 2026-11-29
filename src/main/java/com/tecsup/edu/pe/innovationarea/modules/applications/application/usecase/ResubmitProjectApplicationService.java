package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ResubmitProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;

@Service
public class ResubmitProjectApplicationService implements ResubmitProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationUserLookupPort userLookup;
    private final ApplicationEventLookupPort eventLookup;
    private final Clock clock;
    private final ApplicationStatusNotificationPort notifications;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();

    public ResubmitProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
                                             ApplicationUserLookupPort userLookup,
                                             ApplicationEventLookupPort eventLookup,
                                             Clock clock, ApplicationStatusNotificationPort notifications) {
        this.applicationRepository = applicationRepository;
        this.userLookup = userLookup;
        this.eventLookup = eventLookup;
        this.clock = clock;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public ProjectApplicationResult resubmit(SubmitProjectApplicationCommand command) {
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        application.ensureVisibleByParticipant(command.actorId());
        application.members().forEach(member -> ApplicationUseCaseSupport.ensureUserExists(member.userId(), userLookup));
        Integer maxTeamSize = eventLookup.findCallMaxTeamSize(application.callId()).orElse(null);
        ApplicationUseCaseSupport.ensureTeamSize(application.members().size(), maxTeamSize);
        application.resubmit(command.actorId(), clock.instant(), lifecyclePolicy);
        var saved = applicationRepository.save(application);
        notifications.notifyReviewers(saved.id(), command.actorId(), saved.title(), true);
        return ApplicationApplicationMapper.toResult(saved);
    }
}
