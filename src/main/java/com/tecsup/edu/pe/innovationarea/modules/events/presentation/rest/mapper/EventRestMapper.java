package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeCallStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeChallengeStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeEventEditionStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventUserSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeCallStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeChallengeStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeEventEditionStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateCallForApplicationsRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateChallengeRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateEventEditionRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateInnovationEventRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateEventEditionRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateInnovationEventRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateCallForApplicationsRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateChallengeRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.CallForApplicationsResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.CallForApplicationsSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.ChallengeResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.ChallengeSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventEditionEventResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventEditionResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventEditionSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventUserSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.InnovationEventResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;

import java.util.UUID;

public final class EventRestMapper {

    private EventRestMapper() {
    }

    public static CreateInnovationEventCommand toCommand(CreateInnovationEventRequest request, UUID actorId) {
        return new CreateInnovationEventCommand(request.type(), request.name(), request.description(), actorId);
    }

    public static UpdateInnovationEventCommand toCommand(UUID eventId, UpdateInnovationEventRequest request, UUID actorId) {
        return new UpdateInnovationEventCommand(eventId, request.name(), request.description(), request.active(), actorId);
    }

    public static CreateEventEditionCommand toCommand(UUID eventId, CreateEventEditionRequest request, UUID actorId) {
        return new CreateEventEditionCommand(eventId, request.name(), request.year(), request.period(), request.startDate(),
                request.endDate(), request.status(), actorId);
    }

    public static UpdateEventEditionCommand toCommand(UUID eventId, UUID editionId, UpdateEventEditionRequest request, UUID actorId) {
        return new UpdateEventEditionCommand(eventId, editionId, request.name(), request.year(), request.period(),
                request.startDate(), request.endDate(), actorId);
    }

    public static CreateCallForApplicationsCommand toCommand(UUID editionId, CreateCallForApplicationsRequest request, UUID actorId) {
        return new CreateCallForApplicationsCommand(editionId, request.title(), request.description(), request.startDate(),
                request.endDate(), request.status(), request.rules(), request.requirements(), request.maxTeamSize(), actorId);
    }

    public static UpdateCallForApplicationsCommand toCommand(UUID editionId, UUID callId, UpdateCallForApplicationsRequest request, UUID actorId) {
        return new UpdateCallForApplicationsCommand(editionId, callId, request.title(), request.description(), request.startDate(),
                request.endDate(), request.rules(), request.requirements(), request.maxTeamSize(), actorId);
    }

    public static CreateChallengeCommand toCommand(UUID editionId, CreateChallengeRequest request, UUID actorId) {
        return new CreateChallengeCommand(editionId, request.title(), request.description(), request.problemStatement(),
                request.expectedOutcome(), request.sponsor(), request.innovationLineCode(), request.status(), actorId);
    }

    public static UpdateChallengeCommand toCommand(UUID editionId, UUID challengeId, UpdateChallengeRequest request, UUID actorId) {
        return new UpdateChallengeCommand(editionId, challengeId, request.title(), request.description(),
                request.problemStatement(), request.expectedOutcome(), request.sponsor(), request.innovationLineCode(),
                actorId);
    }

    public static ChangeEventEditionStatusCommand toCommand(UUID eventId, UUID editionId, ChangeEventEditionStatusRequest request, UUID actorId) {
        return new ChangeEventEditionStatusCommand(eventId, editionId, request.status(), actorId);
    }

    public static ChangeCallStatusCommand toCommand(UUID editionId, UUID callId, ChangeCallStatusRequest request, UUID actorId) {
        return new ChangeCallStatusCommand(editionId, callId, request.status(), actorId);
    }

    public static ChangeChallengeStatusCommand toCommand(UUID editionId, UUID challengeId, ChangeChallengeStatusRequest request, UUID actorId) {
        return new ChangeChallengeStatusCommand(editionId, challengeId, request.status(), actorId);
    }

    public static InnovationEventResponse toResponse(InnovationEventResult result) {
        return new InnovationEventResponse(result.id(), result.type(), result.name(), result.description(), result.active(),
                result.createdBy(), result.updatedBy(), result.createdAt(), result.updatedAt());
    }

    public static EventEditionResponse toResponse(EventEditionResult result) {
        return new EventEditionResponse(result.id(), result.eventId(), result.name(), result.year(), result.period(),
                result.startDate(), result.endDate(), result.status(), result.createdBy(), result.updatedBy(),
                result.createdAt(), result.updatedAt());
    }

    public static PageResponse<EventEditionSummaryResponse> toEditionSummaryResponse(PagedResult<EventEditionSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(EventRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static PageResponse<CallForApplicationsSummaryResponse> toCallSummaryResponse(PagedResult<CallForApplicationsSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(EventRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static PageResponse<ChallengeSummaryResponse> toChallengeSummaryResponse(PagedResult<ChallengeSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(EventRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static EventEditionSummaryResponse toResponse(EventEditionSummaryResult result) {
        return new EventEditionSummaryResponse(
                result.id(),
                result.name(),
                result.year(),
                result.period(),
                result.startDate(),
                result.endDate(),
                result.status(),
                new EventEditionEventResponse(result.event().id(), result.event().type(), result.event().name(), result.event().active()),
                result.createdBy(),
                result.updatedBy(),
                result.createdAt(),
                result.updatedAt()
        );
    }

    public static CallForApplicationsResponse toResponse(CallForApplicationsResult result) {
        return new CallForApplicationsResponse(result.id(), result.editionId(), result.title(), result.description(),
                result.startDate(), result.endDate(), result.status(), result.rules(), result.requirements(),
                result.maxTeamSize(), result.createdBy(), result.updatedBy(), result.createdAt(), result.updatedAt());
    }

    public static CallForApplicationsSummaryResponse toResponse(CallForApplicationsSummaryResult result) {
        return new CallForApplicationsSummaryResponse(result.id(), result.editionId(), result.title(), result.description(),
                result.startDate(), result.endDate(), result.status(), result.rules(), result.requirements(),
                result.maxTeamSize(), toResponse(result.edition()), result.createdBy(), toResponse(result.createdByUser()),
                result.updatedBy(), toResponse(result.updatedByUser()), result.createdAt(), result.updatedAt());
    }

    public static ChallengeResponse toResponse(ChallengeResult result) {
        return new ChallengeResponse(result.id(), result.editionId(), result.title(), result.description(),
                result.problemStatement(), result.expectedOutcome(), result.sponsor(), result.innovationLineCode(),
                result.status(), result.createdBy(), result.updatedBy(), result.createdAt(), result.updatedAt());
    }

    public static ChallengeSummaryResponse toResponse(ChallengeSummaryResult result) {
        return new ChallengeSummaryResponse(result.id(), result.editionId(), result.title(), result.description(),
                result.problemStatement(), result.expectedOutcome(), result.sponsor(), result.innovationLineCode(),
                result.status(), toResponse(result.edition()), result.createdBy(), toResponse(result.createdByUser()),
                result.updatedBy(), toResponse(result.updatedByUser()), result.createdAt(), result.updatedAt());
    }

    public static EventUserSummaryResponse toResponse(EventUserSummaryResult result) {
        if (result == null) {
            return null;
        }
        return new EventUserSummaryResponse(result.id(), result.fullName(), result.institutionalEmail(),
                result.userType(), result.campusCode(), result.photoUrl());
    }
}
