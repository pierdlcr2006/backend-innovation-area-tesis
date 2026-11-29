package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationRestMapperTest {

    @Test
    void exposesUiActionsForSubmittedApplication() {
        var response = ApplicationRestMapper.toResponse(summary("SUBMITTED"));

        assertThat(response.eventName()).isEqualTo("Pitch Competition");
        assertThat(response.editionName()).isEqualTo("Edicion 2026-II");
        assertThat(response.callTitle()).isEqualTo("Convocatoria 2026-II");
        assertThat(response.availableActions()).containsExactly("VIEW", "EDIT", "WITHDRAW", "ATTACH_DOCUMENT");
    }

    @Test
    void exposesOnlyViewForClosedLifecycleState() {
        assertThat(ApplicationRestMapper.toResponse(summary("WITHDRAWN")).availableActions())
                .containsExactly("VIEW");
    }

    private ProjectApplicationSummaryResult summary(String status) {
        Instant now = Instant.parse("2026-09-26T22:00:00Z");
        return new ProjectApplicationSummaryResult(UUID.randomUUID(), "Propuesta", "OPEN_CALL", status,
                "Pitch Competition", "Edicion 2026-II", "Convocatoria 2026-II", null, "Piero De la Cruz",
                UUID.randomUUID(), UUID.randomUUID(), null, null, "LIMA", "SOFTWARE", UUID.randomUUID(),
                null, null, 3, 2, now, now, now);
    }
}
