package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationDocumentRequirementResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationRequirementsResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetApplicationRequirementsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class GetApplicationRequirementsService implements GetApplicationRequirementsUseCase {

    private static final Set<String> BLOCKING_STATUSES = Set.of(
            "DRAFT", "SUBMITTED", "UNDER_REVIEW", "OBSERVED", "PRE_SELECTED", "ACCEPTED", "CONVERTED_TO_PROJECT");

    private final ApplicationEventLookupPort eventLookup;
    private final ApplicationUserLookupPort userLookup;
    private final ProjectApplicationRepositoryPort applicationRepository;

    public GetApplicationRequirementsService(ApplicationEventLookupPort eventLookup,
                                             ApplicationUserLookupPort userLookup,
                                             ProjectApplicationRepositoryPort applicationRepository) {
        this.eventLookup = eventLookup;
        this.userLookup = userLookup;
        this.applicationRepository = applicationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationRequirementsResult get(UUID editionId, String originValue, UUID callId, UUID challengeId,
                                             UUID actorId) {
        ApplicationUseCaseSupport.ensureUserExists(actorId, userLookup);
        ApplicationOriginType originType = ApplicationUseCaseSupport.parseOriginType(originValue);
        if (originType == ApplicationOriginType.TEACHER_REFERRAL) {
            ApplicationUseCaseSupport.ensureTeacher(actorId, userLookup);
        }
        ApplicationUseCaseSupport.ApplicationEventScope scope;
        boolean acceptingApplications;
        try {
            scope = ApplicationUseCaseSupport.resolveEventScope(originType, editionId, callId, challengeId, eventLookup);
            acceptingApplications = true;
        } catch (BusinessException exception) {
            if (callId != null || !"APPLICATION_CALL_NOT_OPEN".equals(exception.code())) {
                throw exception;
            }
            scope = new ApplicationUseCaseSupport.ApplicationEventScope(null, null);
            acceptingApplications = false;
        }
        var context = eventLookup.findRequirementsContext(editionId, scope.callId(), scope.challengeId())
                .orElseThrow(() -> new BusinessException("APPLICATION_REQUIREMENTS_NOT_FOUND",
                        "No se encontraron los requisitos de la edicion solicitada"));

        boolean alreadyApplied = originType != ApplicationOriginType.TEACHER_REFERRAL
                && applicationRepository.existsByApplicantUserIdAndEventEditionIdAndStatuses(
                actorId, editionId, BLOCKING_STATUSES);
        List<String> blockingReasons = new ArrayList<>();
        if (!acceptingApplications) {
            blockingReasons.add("Esta edición aún no tiene una convocatoria abierta.");
        }
        if (alreadyApplied) {
            blockingReasons.add("Ya existe una postulacion activa del participante para esta edicion");
        }

        return new ApplicationRequirementsResult(blockingReasons.isEmpty(), List.copyOf(blockingReasons), originType.name(),
                context.eventType(), context.eventName(), context.editionId(), context.editionName(),
                context.editionStartDate(), context.editionEndDate(), context.callId(), context.callTitle(), context.callDescription(), context.callStartDate(), context.callEndDate(),
                context.callRules(), context.callRequirements(), context.maxTeamSize(), context.challengeId(),
                context.challengeTitle(), context.challengeProblem(), context.challengeExpectedOutcome(),
                context.challengeSponsor(), context.challengeInnovationLineCode(), documentRequirements());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChallengeOption> listOpenChallenges(UUID editionId) {
        if (!eventLookup.findOpenEditionEventType(editionId).filter("INNOVATION_CHALLENGE"::equals).isPresent()) {
            return List.of();
        }
        return eventLookup.findOpenChallengeIdsForEdition(editionId).stream()
                .flatMap(id -> eventLookup.findRequirementsContext(editionId, null, id)
                        .map(context -> new ChallengeOption(id, context.challengeTitle())).stream())
                .toList();
    }

    private List<ApplicationDocumentRequirementResult> documentRequirements() {
        return Arrays.stream(ApplicationDocumentType.values())
                .map(type -> new ApplicationDocumentRequirementResult(type.name(),
                        ApplicationDocumentPolicy.MAX_FILE_SIZE_BYTES,
                        ApplicationDocumentPolicy.allowedExtensions(type).stream().sorted().toList(),
                        ApplicationDocumentPolicy.allowedContentTypes(type).stream().sorted().toList()))
                .toList();
    }
}
