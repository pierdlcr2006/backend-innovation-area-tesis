package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.CallForApplicationsJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.ChallengeJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.EventEditionJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.InnovationEventJpaEntity;

public final class EventPersistenceMapper {

    private EventPersistenceMapper() {
    }

    public static InnovationEvent toDomain(InnovationEventJpaEntity entity) {
        return new InnovationEvent(
                entity.getId(),
                InnovationEventType.valueOf(entity.getType()),
                entity.getName(),
                entity.getDescription(),
                entity.isActive(),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static InnovationEventJpaEntity toEntity(InnovationEvent domain) {
        InnovationEventJpaEntity entity = new InnovationEventJpaEntity();
        entity.setId(domain.id());
        entity.setType(domain.type().name());
        entity.setName(domain.name());
        entity.setDescription(domain.description());
        entity.setActive(domain.active());
        entity.setCreatedBy(domain.createdBy());
        entity.setUpdatedBy(domain.updatedBy());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }

    public static EventEdition toDomain(EventEditionJpaEntity entity) {
        return new EventEdition(
                entity.getId(),
                entity.getEventId(),
                entity.getName(),
                entity.getYear(),
                EventPeriod.valueOf(entity.getPeriod()),
                entity.getStartDate(),
                entity.getEndDate(),
                EventEditionStatus.valueOf(entity.getStatus()),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static EventEditionJpaEntity toEntity(EventEdition domain) {
        EventEditionJpaEntity entity = new EventEditionJpaEntity();
        entity.setId(domain.id());
        entity.setEventId(domain.eventId());
        entity.setName(domain.name());
        entity.setYear(domain.year());
        entity.setPeriod(domain.period().name());
        entity.setStartDate(domain.startDate());
        entity.setEndDate(domain.endDate());
        entity.setStatus(domain.status().name());
        entity.setCreatedBy(domain.createdBy());
        entity.setUpdatedBy(domain.updatedBy());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }

    public static CallForApplications toDomain(CallForApplicationsJpaEntity entity) {
        return new CallForApplications(
                entity.getId(),
                entity.getEditionId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStartDate(),
                entity.getEndDate(),
                CallStatus.valueOf(entity.getStatus()),
                entity.getRules(),
                entity.getRequirements(),
                entity.getMaxTeamSize(),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static CallForApplicationsJpaEntity toEntity(CallForApplications domain) {
        CallForApplicationsJpaEntity entity = new CallForApplicationsJpaEntity();
        entity.setId(domain.id());
        entity.setEditionId(domain.editionId());
        entity.setTitle(domain.title());
        entity.setDescription(domain.description());
        entity.setStartDate(domain.startDate());
        entity.setEndDate(domain.endDate());
        entity.setStatus(domain.status().name());
        entity.setRules(domain.rules());
        entity.setRequirements(domain.requirements());
        entity.setMaxTeamSize(domain.maxTeamSize());
        entity.setCreatedBy(domain.createdBy());
        entity.setUpdatedBy(domain.updatedBy());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }

    public static Challenge toDomain(ChallengeJpaEntity entity) {
        return new Challenge(
                entity.getId(),
                entity.getEditionId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getProblemStatement(),
                entity.getExpectedOutcome(),
                entity.getSponsor(),
                entity.getInnovationLineCode(),
                ChallengeStatus.valueOf(entity.getStatus()),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static ChallengeJpaEntity toEntity(Challenge domain) {
        ChallengeJpaEntity entity = new ChallengeJpaEntity();
        entity.setId(domain.id());
        entity.setEditionId(domain.editionId());
        entity.setTitle(domain.title());
        entity.setDescription(domain.description());
        entity.setProblemStatement(domain.problemStatement());
        entity.setExpectedOutcome(domain.expectedOutcome());
        entity.setSponsor(domain.sponsor());
        entity.setInnovationLineCode(domain.innovationLineCode());
        entity.setStatus(domain.status().name());
        entity.setCreatedBy(domain.createdBy());
        entity.setUpdatedBy(domain.updatedBy());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }
}
