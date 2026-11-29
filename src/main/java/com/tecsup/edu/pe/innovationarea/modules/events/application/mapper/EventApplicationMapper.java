package com.tecsup.edu.pe.innovationarea.modules.events.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;

public final class EventApplicationMapper {

    private EventApplicationMapper() {
    }

    public static InnovationEventResult toResult(InnovationEvent event) {
        return new InnovationEventResult(
                event.id(),
                event.type().name(),
                event.name(),
                event.description(),
                event.active(),
                event.createdBy(),
                event.updatedBy(),
                event.createdAt(),
                event.updatedAt()
        );
    }

    public static EventEditionResult toResult(EventEdition edition) {
        return new EventEditionResult(
                edition.id(),
                edition.eventId(),
                edition.name(),
                edition.year(),
                edition.period().name(),
                edition.startDate(),
                edition.endDate(),
                edition.status().name(),
                edition.createdBy(),
                edition.updatedBy(),
                edition.createdAt(),
                edition.updatedAt()
        );
    }

    public static CallForApplicationsResult toResult(CallForApplications call) {
        return new CallForApplicationsResult(
                call.id(),
                call.editionId(),
                call.title(),
                call.description(),
                call.startDate(),
                call.endDate(),
                call.status().name(),
                call.rules(),
                call.requirements(),
                call.maxTeamSize(),
                call.createdBy(),
                call.updatedBy(),
                call.createdAt(),
                call.updatedAt()
        );
    }

    public static ChallengeResult toResult(Challenge challenge) {
        return new ChallengeResult(
                challenge.id(),
                challenge.editionId(),
                challenge.title(),
                challenge.description(),
                challenge.problemStatement(),
                challenge.expectedOutcome(),
                challenge.sponsor(),
                challenge.innovationLineCode(),
                challenge.status().name(),
                challenge.createdBy(),
                challenge.updatedBy(),
                challenge.createdAt(),
                challenge.updatedAt()
        );
    }
}
