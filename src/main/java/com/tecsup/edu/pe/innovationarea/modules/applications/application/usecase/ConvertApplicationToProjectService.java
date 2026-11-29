package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationProjectConversionPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class ConvertApplicationToProjectService {
    private final ApplicationProjectConversionPort conversions;
    private final ProjectApplicationRepositoryPort applications;
    private final CreateProjectUseCase projects;
    private final AddProjectMemberUseCase membership;
    private final ApplicationStatusNotificationPort notifications;
    private final Clock clock;

    public ConvertApplicationToProjectService(ApplicationProjectConversionPort conversions,
                                              ProjectApplicationRepositoryPort applications,
                                              CreateProjectUseCase projects,
                                              AddProjectMemberUseCase membership,
                                              ApplicationStatusNotificationPort notifications, Clock clock) {
        this.conversions = conversions;
        this.applications = applications;
        this.projects = projects;
        this.membership = membership;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public UUID getProjectId(UUID applicationId) {
        return conversions.findProjectId(applicationId)
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
    }

    @Transactional(readOnly = true)
    public UUID getOwnProjectId(UUID applicationId, UUID userId) {
        applications.findById(applicationId)
                .filter(application -> userId.equals(application.applicantUserId()))
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
        return getProjectId(applicationId);
    }

    @Transactional
    public UUID convert(UUID applicationId, CreateProjectCommand command) {
        if (!conversions.lockApplication(applicationId)) {
            throw new ProjectApplicationNotFoundException(applicationId);
        }
        return conversions.findProjectId(applicationId).orElseGet(() -> create(applicationId, command));
    }

    private UUID create(UUID applicationId, CreateProjectCommand command) {
        var application = applications.findById(applicationId)
                .orElseThrow(() -> new ProjectApplicationNotFoundException(applicationId));
        if (application.status() != ApplicationStatus.ACCEPTED) {
            throw new BusinessException("APPLICATION_CONVERSION_REQUIRES_ACCEPTANCE",
                    "Solo se pueden convertir postulaciones aceptadas.");
        }

        var actor = command.actorId();
        var project = projects.create(command);
        Stream.concat(Stream.of(application.applicantUserId()), application.members().stream().map(ApplicationMember::userId))
                .distinct()
                .filter(userId -> !userId.equals(actor))
                .forEach(userId -> membership.addMember(new AddProjectMemberCommand(project.id(), userId,
                        userId.equals(application.applicantUserId()) ? "OWNER" : "MEMBER", actor)));

        var now = clock.instant();
        application.markConverted(actor, now, new ApplicationLifecyclePolicy());
        applications.save(application);
        conversions.link(applicationId, project.id(), actor, now);
        notifications.notifyRecipient(applicationId, application.applicantUserId(), application.title(),
                application.status().name(), null);
        if (application.teacherReferrerUserId() != null && !application.teacherReferrerUserId().equals(application.applicantUserId())) {
            notifications.notifyReferrer(applicationId, application.teacherReferrerUserId(), application.title(),
                    application.status().name(), null);
        }
        return project.id();
    }
}
