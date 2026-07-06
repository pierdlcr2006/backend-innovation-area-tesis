package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeCallStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CallForApplicationsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-06-01T00:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void allowsMultipleDraftCallsForSameEdition() {
        UUID editionId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(openEdition(editionId));
        var callRepository = new InMemoryCallForApplicationsRepository();
        var service = new CreateCallForApplicationsService(editionRepository, callRepository, CLOCK);

        service.create(createCommand(editionId, "Convocatoria regular", "DRAFT",
                LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-15")));
        service.create(createCommand(editionId, "Convocatoria extraordinaria", "DRAFT",
                LocalDate.parse("2026-06-16"), LocalDate.parse("2026-06-30")));

        assertThat(callRepository.findAllByEditionId(editionId)).hasSize(2);
    }

    @Test
    void rejectsOpeningSecondCallWhenEditionAlreadyHasOpenCall() {
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(openEdition(editionId));
        var callRepository = new InMemoryCallForApplicationsRepository();
        var openCall = call(editionId, "Convocatoria regular", CallStatus.OPEN,
                LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-15"), actorId);
        var draftCall = call(editionId, "Convocatoria extraordinaria", CallStatus.DRAFT,
                LocalDate.parse("2026-06-16"), LocalDate.parse("2026-06-30"), actorId);
        callRepository.save(openCall);
        callRepository.save(draftCall);
        var service = new ChangeCallStatusService(editionRepository, callRepository, CLOCK);

        assertThatThrownBy(() -> service.change(new ChangeCallStatusCommand(editionId, draftCall.id(), "OPEN", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CALL_OPEN_ALREADY_EXISTS");
    }

    @Test
    void allowsOpeningAdditionalCallWhenPreviousCallIsClosed() {
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(openEdition(editionId));
        var callRepository = new InMemoryCallForApplicationsRepository();
        callRepository.save(call(editionId, "Convocatoria regular", CallStatus.CLOSED,
                LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-15"), actorId));
        var draftCall = call(editionId, "Convocatoria extraordinaria", CallStatus.DRAFT,
                LocalDate.parse("2026-06-16"), LocalDate.parse("2026-06-30"), actorId);
        callRepository.save(draftCall);
        var service = new ChangeCallStatusService(editionRepository, callRepository, CLOCK);

        var result = service.change(new ChangeCallStatusCommand(editionId, draftCall.id(), "OPEN", actorId));

        assertThat(result.status()).isEqualTo("OPEN");
    }

    @Test
    void rejectsCreatingCallOutsideEditionDateRange() {
        UUID editionId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(openEdition(editionId));
        var callRepository = new InMemoryCallForApplicationsRepository();
        var service = new CreateCallForApplicationsService(editionRepository, callRepository, CLOCK);

        assertThatThrownBy(() -> service.create(createCommand(editionId, "Convocatoria fuera de rango", "DRAFT",
                LocalDate.parse("2026-06-20"), LocalDate.parse("2026-08-01"))))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CALL_DATES_OUT_OF_EDITION");
    }

    @Test
    void rejectsOpeningCallWhenEditionIsNotOpen() {
        UUID editionId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        var editionRepository = new InMemoryEventEditionRepository(draftEdition(editionId));
        var callRepository = new InMemoryCallForApplicationsRepository();
        var draftCall = call(editionId, "Convocatoria regular", CallStatus.DRAFT,
                LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-15"), actorId);
        callRepository.save(draftCall);
        var service = new ChangeCallStatusService(editionRepository, callRepository, CLOCK);

        assertThatThrownBy(() -> service.change(new ChangeCallStatusCommand(editionId, draftCall.id(), "OPEN", actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_CALL_OPEN_NOT_ALLOWED");
    }

    private static CreateCallForApplicationsCommand createCommand(UUID editionId, String title, String status,
                                                                  LocalDate startDate, LocalDate endDate) {
        return new CreateCallForApplicationsCommand(
                editionId,
                title,
                "Descripcion",
                startDate,
                endDate,
                status,
                "Reglas",
                "Requisitos",
                5,
                UUID.randomUUID()
        );
    }

    private static EventEdition openEdition(UUID editionId) {
        return edition(editionId, EventEditionStatus.OPEN);
    }

    private static EventEdition draftEdition(UUID editionId) {
        return edition(editionId, EventEditionStatus.DRAFT);
    }

    private static EventEdition edition(UUID editionId, EventEditionStatus status) {
        return new EventEdition(
                editionId,
                UUID.randomUUID(),
                "Pitch Competition 2026",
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

    private static CallForApplications call(UUID editionId, String title, CallStatus status, LocalDate startDate,
                                            LocalDate endDate, UUID actorId) {
        return CallForApplications.create(editionId, title, "Descripcion", startDate, endDate, status,
                "Reglas", "Requisitos", 5, actorId, NOW);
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

    private static class InMemoryCallForApplicationsRepository implements CallForApplicationsRepositoryPort {

        private final Map<UUID, CallForApplications> calls = new LinkedHashMap<>();

        @Override
        public Optional<CallForApplications> findById(UUID id) {
            return Optional.ofNullable(calls.get(id));
        }

        @Override
        public List<CallForApplications> findAllByEditionId(UUID editionId) {
            return calls.values().stream()
                    .filter(call -> call.editionId().equals(editionId))
                    .toList();
        }

        @Override
        public boolean existsOpenByEditionId(UUID editionId) {
            return calls.values().stream()
                    .anyMatch(call -> call.editionId().equals(editionId) && call.status() == CallStatus.OPEN);
        }

        @Override
        public CallForApplications save(CallForApplications call) {
            calls.put(call.id(), call);
            return call;
        }
    }
}
