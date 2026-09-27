package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UpdateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UpdateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateProjectApplicationService implements UpdateProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationUserLookupPort userLookup;
    private final ApplicationEventLookupPort eventLookup;
    private final Clock clock;

    public UpdateProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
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
    public ProjectApplicationResult update(UpdateProjectApplicationCommand command) {
        ApplicationUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        application.ensureEditableBy(command.actorId());
        var now = clock.instant();
        var members = ApplicationUseCaseSupport.toMembers(application.applicantUserId(), command.members(),
                application.members(), now, userLookup);
        Integer maxTeamSize = eventLookup.findCallMaxTeamSize(application.callId()).orElse(null);
        ApplicationUseCaseSupport.ensureTeamSize(members.size(), maxTeamSize);
        application.updateProposal(command.title(), command.problem(), command.solution(), command.expectedImpact(),
                command.campusCode(), command.careerCode(), members, command.actorId(), now);
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
