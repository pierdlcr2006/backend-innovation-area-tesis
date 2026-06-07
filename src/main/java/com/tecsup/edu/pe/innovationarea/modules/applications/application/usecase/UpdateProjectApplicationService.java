package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UpdateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UpdateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateProjectApplicationService implements UpdateProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationUserLookupPort userLookup;
    private final Clock clock;

    public UpdateProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
                                           ApplicationUserLookupPort userLookup,
                                           Clock clock) {
        this.applicationRepository = applicationRepository;
        this.userLookup = userLookup;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult update(UpdateProjectApplicationCommand command) {
        ApplicationUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        var now = clock.instant();
        var members = ApplicationUseCaseSupport.toMembers(application.applicantUserId(), command.members(), now, userLookup);
        application.updateProposal(command.title(), command.problem(), command.solution(), command.expectedImpact(),
                command.campusCode(), command.careerCode(), members, command.actorId(), now);
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
