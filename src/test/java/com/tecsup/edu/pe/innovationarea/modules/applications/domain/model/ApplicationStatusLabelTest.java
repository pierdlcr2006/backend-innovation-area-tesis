package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationStatusLabelTest {

    @Test
    void everyStatusHasSpanishHumanReadableLabel() {
        assertThat(ApplicationStatus.values()).allSatisfy(status ->
                assertThat(status.label()).isNotBlank().doesNotContain("_"));
        assertThat(ApplicationStatus.OBSERVED.label()).isEqualTo("Observada");
        assertThat(ApplicationStatus.ACCEPTED.label()).isEqualTo("Aceptada");
    }
}
