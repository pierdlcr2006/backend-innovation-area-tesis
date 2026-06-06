package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.CreateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.CreateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateProjectApplicationService implements CreateProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationUserLookupPort userLookup;
    private final ApplicationEventLookupPort eventLookup;
    private final Clock clock;

    public CreateProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
                                           ApplicationUserLookupPort userLookup,
                                           ApplicationEventLookupPort eventLookup,
                                           Clock clock) {
        this.applicationRepository = applicationRepository;
        this.userLookup = userLookup;
        this.eventLookup = eventLookup;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult create(CreateProjectApplicationCommand command) {
        ApplicationUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        if (command.teacherReferrerUserId() != null) {
            ApplicationUseCaseSupport.ensureUserExists(command.teacherReferrerUserId(), userLookup);
        }
        var originType = ApplicationUseCaseSupport.parseOriginType(command.originType());
        ApplicationUseCaseSupport.ensureEventScope(originType, command.eventEditionId(), command.callId(),
                command.challengeId(), eventLookup);
        var now = clock.instant();
        var application = ProjectApplication.create(command.title(), command.problem(), command.solution(),
                command.expectedImpact(), originType, command.eventEditionId(), command.callId(), command.challengeId(),
                command.innovationLineCode(), command.campusCode(), command.careerCode(), command.actorId(),
                command.teacherReferrerUserId(), ApplicationUseCaseSupport.toMembers(command.actorId(), command.members(),
                now, userLookup), command.actorId(), now);
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
