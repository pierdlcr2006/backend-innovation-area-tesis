package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.CreateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.CreateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import java.util.Set;
import java.util.UUID;

@Service
public class CreateProjectApplicationService implements CreateProjectApplicationUseCase {

    private static final Set<String> SELF_APPLICATION_BLOCKING_STATUSES = Set.of(
            "DRAFT",
            "SUBMITTED",
            "UNDER_REVIEW",
            "OBSERVED",
            "PRE_SELECTED",
            "ACCEPTED",
            "CONVERTED_TO_PROJECT"
    );

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationDocumentStoragePort documentStorage;
    private final ApplicationUserLookupPort userLookup;
    private final ApplicationEventLookupPort eventLookup;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();
    private final Clock clock;
    private final ApplicationStatusNotificationPort notifications;

    public CreateProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository,
                                           ApplicationDocumentStoragePort documentStorage,
                                           ApplicationUserLookupPort userLookup,
                                           ApplicationEventLookupPort eventLookup,
                                           Clock clock, ApplicationStatusNotificationPort notifications) {
        this.applicationRepository = applicationRepository;
        this.documentStorage = documentStorage;
        this.userLookup = userLookup;
        this.eventLookup = eventLookup;
        this.clock = clock;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public ProjectApplicationResult create(CreateProjectApplicationCommand command) {
        ApplicationDocumentPolicy.validate(ApplicationDocumentType.PROPOSAL, command.fileName(), command.contentType(),
                command.fileSize(), command.content());
        ApplicationUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var originType = ApplicationUseCaseSupport.parseOriginType(command.originType());
        UUID teacherReferrerUserId = normalizeTeacherReferrer(command, originType);
        var eventScope = ApplicationUseCaseSupport.resolveEventScope(originType, command.eventEditionId(), command.callId(),
                command.challengeId(), eventLookup);
        var requirements = eventLookup.findRequirementsContext(command.eventEditionId(), eventScope.callId(),
                        eventScope.challengeId())
                .orElseThrow(() -> new BusinessException("APPLICATION_REQUIREMENTS_NOT_FOUND",
                        "No se encontraron los requisitos de la edicion solicitada"));
        UUID applicantUserId = resolveApplicant(command, originType);
        ensureNoActiveSelfApplication(applicantUserId, command.eventEditionId());
        var now = clock.instant();
        var selectedMembers = command.members();
        if (command.teamId() != null) {
            if (originType == ApplicationOriginType.TEACHER_REFERRAL || (selectedMembers != null && !selectedMembers.isEmpty())) {
                throw new BusinessException("APPLICATION_TEAM_SELECTION_INVALID",
                        "Envía un equipo o una lista de integrantes, según el tipo de postulación.");
            }
            selectedMembers = applicationRepository.lockAvailableTeamMembers(command.teamId(), applicantUserId)
                    .orElseThrow(() -> new BusinessException("APPLICATION_TEAM_UNAVAILABLE",
                            "Elige un equipo activo que lideres y que aún esté disponible para vincular."))
                    .stream().map(ApplicationMemberCommand::new).toList();
        }
        var members = ApplicationUseCaseSupport.toMembers(applicantUserId, selectedMembers, now, userLookup);
        ApplicationUseCaseSupport.ensureTeamSize(members.size(), requirements.maxTeamSize());
        String innovationLineCode = originType == ApplicationOriginType.CHALLENGE
                ? requirements.challengeInnovationLineCode()
                : command.innovationLineCode();
        var application = ProjectApplication.create(command.title(), command.problem(), command.solution(),
                command.expectedImpact(), originType, command.eventEditionId(), eventScope.callId(), eventScope.challengeId(),
                innovationLineCode, command.campusCode(), command.careerCode(), applicantUserId,
                teacherReferrerUserId, members, command.actorId(), now);
        var stored = documentStorage.store(new ApplicationDocumentStorageRequest(application.id(), command.fileName(),
                command.contentType(), command.fileSize(), command.content()));
        application.addInitialProposalDocument(stored.fileName(), stored.fileUrl(), stored.contentType(),
                stored.size(), command.actorId(), now);
        application.sendOnCreate(command.actorId(), now, lifecyclePolicy);
        var saved = applicationRepository.save(application);
        if (command.teamId() != null) {
            applicationRepository.linkTeam(saved.id(), command.teamId(), now);
        }
        notifications.notifyReviewers(saved.id(), command.actorId(), saved.title(), false);
        return ApplicationApplicationMapper.toResult(saved);
    }

    private UUID resolveApplicant(CreateProjectApplicationCommand command, ApplicationOriginType originType) {
        if (originType != ApplicationOriginType.TEACHER_REFERRAL) {
            return command.actorId();
        }
        if (command.members() == null || command.members().isEmpty() || command.members().getFirst().userId() == null) {
            throw new BusinessException("APPLICATION_REFERRED_GROUP_REQUIRED",
                    "La referencia del docente debe incluir al menos un estudiante; el primero sera el lider");
        }
        UUID applicantUserId = command.members().getFirst().userId();
        if (applicantUserId.equals(command.actorId())) {
            throw new BusinessException("APPLICATION_REFERRED_STUDENT_REQUIRED",
                    "El docente referente no puede ser el lider del grupo referido");
        }
        ApplicationUseCaseSupport.ensureUserExists(applicantUserId, userLookup);
        return applicantUserId;
    }

    private void ensureNoActiveSelfApplication(UUID applicantUserId, UUID eventEditionId) {
        boolean alreadyApplied = applicationRepository.existsByApplicantUserIdAndEventEditionIdAndStatuses(
                applicantUserId,
                eventEditionId,
                SELF_APPLICATION_BLOCKING_STATUSES
        );
        if (alreadyApplied) {
            throw new BusinessException("APPLICATION_ALREADY_EXISTS",
                    "User already has an active application for this event edition");
        }
    }

    private UUID normalizeTeacherReferrer(CreateProjectApplicationCommand command, ApplicationOriginType originType) {
        if (originType != ApplicationOriginType.TEACHER_REFERRAL) {
            if (command.teacherReferrerUserId() != null) {
                throw new BusinessException("APPLICATION_TEACHER_NOT_ALLOWED", "Teacher referrer is only allowed for teacher referrals");
            }
            return null;
        }
        UUID teacherReferrerUserId = command.teacherReferrerUserId() == null
                ? command.actorId()
                : command.teacherReferrerUserId();
        if (!teacherReferrerUserId.equals(command.actorId())) {
            throw new BusinessException("APPLICATION_TEACHER_ACTOR_MISMATCH", "Teacher referral must be submitted by the teacher referrer");
        }
        ApplicationUseCaseSupport.ensureTeacher(teacherReferrerUserId, userLookup);
        return teacherReferrerUserId;
    }
}
