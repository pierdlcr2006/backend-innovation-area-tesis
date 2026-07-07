package com.tecsup.edu.pe.innovationarea.modules.events.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventEditionUpdateTest {

    @Test
    void updatesDraftEditionDetails() {
        UUID actorId = UUID.randomUUID();
        EventEdition edition = EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-I",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-05-01"),
                LocalDate.parse("2026-06-30"),
                EventEditionStatus.DRAFT,
                actorId,
                Instant.parse("2026-01-01T00:00:00Z")
        );

        UUID updaterId = UUID.randomUUID();
        EventEdition updated = edition.updateDetails(
                "Pitch 2026-II",
                2026,
                EventPeriod.END_YEAR,
                LocalDate.parse("2026-11-01"),
                LocalDate.parse("2026-12-15"),
                updaterId,
                Instant.parse("2026-01-02T00:00:00Z")
        );

        assertThat(updated.id()).isEqualTo(edition.id());
        assertThat(updated.status()).isEqualTo(EventEditionStatus.DRAFT);
        assertThat(updated.period()).isEqualTo(EventPeriod.END_YEAR);
        assertThat(updated.updatedBy()).isEqualTo(updaterId);
    }

    @Test
    void rejectsEditionUpdateWhenStatusIsNotDraft() {
        EventEdition edition = EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-I",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-05-01"),
                LocalDate.parse("2026-06-30"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        ).changeStatus(EventEditionStatus.OPEN, UUID.randomUUID(), Instant.parse("2026-01-02T00:00:00Z"));

        assertThatThrownBy(() -> edition.updateDetails(
                "Pitch 2026-I Actualizado",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-06-02"),
                LocalDate.parse("2026-07-16"),
                UUID.randomUUID(),
                Instant.parse("2026-01-03T00:00:00Z")
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only DRAFT event editions can be edited");
    }

    @Test
    void acceptsDatesInsideDeclaredPeriod() {
        EventEdition midYear = EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-I",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-01-01"),
                LocalDate.parse("2026-06-30"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        );
        EventEdition endYear = EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-II",
                2026,
                EventPeriod.END_YEAR,
                LocalDate.parse("2026-07-01"),
                LocalDate.parse("2026-12-31"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        );

        assertThat(midYear.period()).isEqualTo(EventPeriod.MID_YEAR);
        assertThat(endYear.period()).isEqualTo(EventPeriod.END_YEAR);
    }

    @Test
    void rejectsMidYearEditionThatCrossesToSecondSemester() {
        assertThatThrownBy(() -> EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-I",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2026-06-01"),
                LocalDate.parse("2026-07-01"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_EDITION_DATES_OUT_OF_PERIOD");
    }

    @Test
    void rejectsEndYearEditionThatStartsBeforeSecondSemester() {
        assertThatThrownBy(() -> EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-II",
                2026,
                EventPeriod.END_YEAR,
                LocalDate.parse("2026-06-30"),
                LocalDate.parse("2026-12-31"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_EDITION_DATES_OUT_OF_PERIOD");
    }

    @Test
    void rejectsEditionDatesOutsideDeclaredYear() {
        assertThatThrownBy(() -> EventEdition.create(
                UUID.randomUUID(),
                "Pitch 2026-I",
                2026,
                EventPeriod.MID_YEAR,
                LocalDate.parse("2025-12-31"),
                LocalDate.parse("2026-06-30"),
                EventEditionStatus.DRAFT,
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z")
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EVENT_EDITION_DATES_OUT_OF_YEAR");
    }
}
