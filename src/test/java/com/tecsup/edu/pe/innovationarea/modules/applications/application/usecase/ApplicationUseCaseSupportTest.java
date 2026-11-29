package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationRequirementsContext;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationUseCaseSupportTest {

    @Test
    void resolvesSingleOpenChallengeAutomatically() {
        UUID editionId = UUID.randomUUID();
        UUID challengeId = UUID.randomUUID();
        var eventLookup = new InMemoryApplicationEventLookup(List.of(challengeId));

        var result = ApplicationUseCaseSupport.resolveEventScope(ApplicationOriginType.CHALLENGE,
                editionId, null, null, eventLookup);

        assertThat(result.challengeId()).isEqualTo(challengeId);
    }

    @Test
    void requiresChallengeIdWhenEditionHasMultipleOpenChallenges() {
        UUID editionId = UUID.randomUUID();
        var eventLookup = new InMemoryApplicationEventLookup(List.of(UUID.randomUUID(), UUID.randomUUID()));

        assertThatThrownBy(() -> ApplicationUseCaseSupport.resolveEventScope(ApplicationOriginType.CHALLENGE,
                editionId, null, null, eventLookup))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("APPLICATION_CHALLENGE_REQUIRED");
    }

    @Test
    void acceptsExplicitOpenChallengeWhenEditionHasMultipleOpenChallenges() {
        UUID editionId = UUID.randomUUID();
        UUID challengeId = UUID.randomUUID();
        var eventLookup = new InMemoryApplicationEventLookup(List.of(challengeId, UUID.randomUUID()));

        var result = ApplicationUseCaseSupport.resolveEventScope(ApplicationOriginType.CHALLENGE,
                editionId, null, challengeId, eventLookup);

        assertThat(result.challengeId()).isEqualTo(challengeId);
    }

    @Test
    void rejectsTeamThatExceedsCallLimit() {
        assertThatThrownBy(() -> ApplicationUseCaseSupport.ensureTeamSize(5, 4))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("APPLICATION_TEAM_SIZE_EXCEEDED");
    }

    private record InMemoryApplicationEventLookup(List<UUID> openChallengeIds) implements ApplicationEventLookupPort {

        @Override
        public Optional<String> findOpenEditionEventType(UUID editionId) {
            return Optional.of("INNOVATION_CHALLENGE");
        }

        @Override
        public Optional<UUID> findActiveOpenCallIdForEdition(UUID editionId) {
            return Optional.empty();
        }

        @Override
        public List<UUID> findOpenChallengeIdsForEdition(UUID editionId) {
            return openChallengeIds;
        }

        @Override
        public boolean existsOpenCallForEdition(UUID callId, UUID editionId) {
            return false;
        }

        @Override
        public boolean existsOpenChallengeForEdition(UUID challengeId, UUID editionId) {
            return openChallengeIds.contains(challengeId);
        }

        @Override
        public Optional<ApplicationRequirementsContext> findRequirementsContext(UUID editionId, UUID callId,
                                                                                UUID challengeId) {
            return Optional.empty();
        }

        @Override
        public Optional<Integer> findCallMaxTeamSize(UUID callId) {
            return Optional.empty();
        }
    }
}
