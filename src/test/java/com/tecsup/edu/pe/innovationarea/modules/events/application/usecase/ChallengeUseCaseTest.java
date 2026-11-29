package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeApplicationLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChallengeUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-06-01T00:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void updatesDraftChallengeDetails() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.DRAFT));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(editionId, ChallengeStatus.DRAFT, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of()), CLOCK);

        var result = service.update(updateCommand(editionId, challenge.id(), "Reto actualizado",
                "Nuevo problema", "SUSTAINABILITY", actorId));

        assertThat(result.title()).isEqualTo("Reto actualizado");
        assertThat(result.problemStatement()).isEqualTo("Nuevo problema");
        assertThat(result.innovationLineCode()).isEqualTo("SUSTAINABILITY");
        assertThat(result.status()).isEqualTo("DRAFT");
    }

    @Test
    void updatesOpenChallengeWithoutApplications() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(editionId, ChallengeStatus.OPEN, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of()), CLOCK);

        var result = service.update(updateCommand(editionId, challenge.id(), "Reto abierto actualizado",
                "Problema actualizado", "DIGITAL_TRANSFORMATION", actorId));

        assertThat(result.title()).isEqualTo("Reto abierto actualizado");
        assertThat(result.problemStatement()).isEqualTo("Problema actualizado");
        assertThat(result.innovationLineCode()).isEqualTo("DIGITAL_TRANSFORMATION");
    }

    @Test
    void rejectsStructuralOpenChallengeChangesWhenItHasApplications() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(editionId, ChallengeStatus.OPEN, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of(challenge.id())), CLOCK);

        assertThatThrownBy(() -> service.update(updateCommand(editionId, challenge.id(), "Reto modificado",
                "Problema modificado", "SUSTAINABILITY", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CHALLENGE_SCOPE_LOCKED");
    }

    @Test
    void allowsNonStructuralOpenChallengeChangesWhenItHasApplications() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(editionId, ChallengeStatus.OPEN, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of(challenge.id())), CLOCK);

        var result = service.update(new UpdateChallengeCommand(editionId, challenge.id(), challenge.title(),
                "Descripcion aclarada", challenge.problemStatement(), "Resultado esperado actualizado",
                "Nuevo sponsor", challenge.innovationLineCode(), actorId));

        assertThat(result.description()).isEqualTo("Descripcion aclarada");
        assertThat(result.expectedOutcome()).isEqualTo("Resultado esperado actualizado");
        assertThat(result.sponsor()).isEqualTo("Nuevo sponsor");
        assertThat(result.title()).isEqualTo(challenge.title());
    }

    @Test
    void rejectsUpdatingClosedOrArchivedChallenges() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var closed = challenge(editionId, ChallengeStatus.CLOSED, actorId);
        var archived = challenge(editionId, ChallengeStatus.ARCHIVED, actorId);
        challengeRepository.save(closed);
        challengeRepository.save(archived);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of()), CLOCK);

        assertThatThrownBy(() -> service.update(updateCommand(editionId, closed.id(), "Reto cerrado",
                "Problema", "SUSTAINABILITY", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CHALLENGE_NOT_EDITABLE");
        assertThatThrownBy(() -> service.update(updateCommand(editionId, archived.id(), "Reto archivado",
                "Problema", "SUSTAINABILITY", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CHALLENGE_NOT_EDITABLE");
    }

    @Test
    void rejectsUpdatingChallengeFromAnotherEdition() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID otherEditionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.INNOVATION_CHALLENGE));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(otherEditionId, ChallengeStatus.DRAFT, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of()), CLOCK);

        assertThatThrownBy(() -> service.update(updateCommand(editionId, challenge.id(), "Reto actualizado",
                "Problema", "SUSTAINABILITY", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CHALLENGE_MISMATCH");
    }

    @Test
    void rejectsUpdatingChallengeForNonInnovationChallengeEdition() {
        UUID eventId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(edition(eventId, editionId, EventEditionStatus.OPEN));
        var eventRepository = new InMemoryInnovationEventRepository(event(eventId, InnovationEventType.PITCH_COMPETITION));
        var challengeRepository = new InMemoryChallengeRepository();
        var challenge = challenge(editionId, ChallengeStatus.DRAFT, actorId);
        challengeRepository.save(challenge);
        var service = new UpdateChallengeService(editionRepository, eventRepository, challengeRepository,
                new InMemoryChallengeApplicationLookup(Set.of()), CLOCK);

        assertThatThrownBy(() -> service.update(updateCommand(editionId, challenge.id(), "Reto actualizado",
                "Problema", "SUSTAINABILITY", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CHALLENGE_NOT_ALLOWED");
    }

    private static UpdateChallengeCommand updateCommand(UUID editionId, UUID challengeId, String title,
                                                        String problemStatement, String innovationLineCode,
                                                        UUID actorId) {
        return new UpdateChallengeCommand(
                editionId,
                challengeId,
                title,
                "Descripcion actualizada",
                problemStatement,
                "Resultado esperado",
                "Centro de Innovacion",
                innovationLineCode,
                actorId
        );
    }

    private static Challenge challenge(UUID editionId, ChallengeStatus status, UUID actorId) {
        return Challenge.create(editionId, "Reto base", "Descripcion", "Problema base",
                "Resultado esperado", "Sponsor", "SUSTAINABILITY", status, actorId, NOW);
    }

    private static EventEdition edition(UUID eventId, UUID editionId, EventEditionStatus status) {
        return new EventEdition(
                editionId,
                eventId,
                "Innovation Challenge 2026",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-06-01"),
                LocalDate.parse("2026-07-15"),
                status,
                UUID.randomUUID(),
                UUID.randomUUID(),
                NOW,
                NOW
        );
    }

    private static InnovationEvent event(UUID eventId, InnovationEventType type) {
        return new InnovationEvent(eventId, type, type.name(), "Evento institucional", true,
                UUID.randomUUID(), UUID.randomUUID(), NOW, NOW);
    }

    private static class InMemoryEventEditionRepository implements EventEditionRepositoryPort {

        private final Map<UUID, EventEdition> editions = new LinkedHashMap<>();

        private InMemoryEventEditionRepository(EventEdition edition) {
            editions.put(edition.id(), edition);
        }

        @Override
        public Optional<EventEdition> findById(UUID id) {
            return Optional.ofNullable(editions.get(id));
        }

        @Override
        public boolean existsByEventIdAndYearAndPeriod(UUID eventId, int year, EventPeriod period) {
            return false;
        }

        @Override
        public boolean existsByEventIdAndYearAndPeriodAndIdNot(UUID eventId, int year, EventPeriod period, UUID editionId) {
            return false;
        }

        @Override
        public List<EventEdition> findAllByEventId(UUID eventId) {
            return editions.values().stream()
                    .filter(edition -> edition.eventId().equals(eventId))
                    .toList();
        }

        @Override
        public EventEdition save(EventEdition edition) {
            editions.put(edition.id(), edition);
            return edition;
        }
    }

    private static class InMemoryInnovationEventRepository implements InnovationEventRepositoryPort {

        private final Map<UUID, InnovationEvent> events = new LinkedHashMap<>();

        private InMemoryInnovationEventRepository(InnovationEvent event) {
            events.put(event.id(), event);
        }

        @Override
        public Optional<InnovationEvent> findById(UUID id) {
            return Optional.ofNullable(events.get(id));
        }

        @Override
        public Optional<InnovationEvent> findByType(InnovationEventType type) {
            return events.values().stream()
                    .filter(event -> event.type() == type)
                    .findFirst();
        }

        @Override
        public List<InnovationEvent> findAll() {
            return List.copyOf(events.values());
        }

        @Override
        public InnovationEvent save(InnovationEvent event) {
            events.put(event.id(), event);
            return event;
        }
    }

    private static class InMemoryChallengeRepository implements ChallengeRepositoryPort {

        private final Map<UUID, Challenge> challenges = new LinkedHashMap<>();

        @Override
        public Optional<Challenge> findById(UUID id) {
            return Optional.ofNullable(challenges.get(id));
        }

        @Override
        public List<Challenge> findAllByEditionId(UUID editionId) {
            return challenges.values().stream()
                    .filter(challenge -> challenge.editionId().equals(editionId))
                    .toList();
        }

        @Override
        public Challenge save(Challenge challenge) {
            challenges.put(challenge.id(), challenge);
            return challenge;
        }
    }

    private record InMemoryChallengeApplicationLookup(Set<UUID> challengesWithApplications) implements ChallengeApplicationLookupPort {

        @Override
        public boolean existsApplicationsByChallengeId(UUID challengeId) {
            return challengesWithApplications.contains(challengeId);
        }
    }
}
