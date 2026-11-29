package com.tecsup.edu.pe.innovationarea.modules.events.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.EventEditionPeriodPolicy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class EventEdition {

    private final UUID id;
    private final UUID eventId;
    private final String name;
    private final int year;
    private final EventPeriod period;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final EventEditionStatus status;
    private final UUID createdBy;
    private final UUID updatedBy;
    private final Instant createdAt;
    private final Instant updatedAt;

    public EventEdition(UUID id, UUID eventId, String name, int year, EventPeriod period, LocalDate startDate,
                        LocalDate endDate, EventEditionStatus status, UUID createdBy, UUID updatedBy,
                        Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Edition id is required");
        this.eventId = Objects.requireNonNull(eventId, "Event id is required");
        this.name = InnovationEvent.requireText(name, "Edition name is required");
        this.year = validateYear(year);
        this.period = Objects.requireNonNull(period, "Edition period is required");
        this.startDate = Objects.requireNonNull(startDate, "Edition start date is required");
        this.endDate = Objects.requireNonNull(endDate, "Edition end date is required");
        validateRange(startDate, endDate);
        this.status = Objects.requireNonNull(status, "Edition status is required");
        this.createdBy = Objects.requireNonNull(createdBy, "Created by is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Updated by is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
    }

    public static EventEdition create(UUID eventId, String name, int year, EventPeriod period, LocalDate startDate,
                                      LocalDate endDate, EventEditionStatus status, UUID actorId, Instant now) {
        EventEditionPeriodPolicy.validate(year, period, startDate, endDate);
        return new EventEdition(UUID.randomUUID(), eventId, name, year, period, startDate, endDate, status, actorId, actorId, now, now);
    }

    public EventEdition changeStatus(EventEditionStatus nextStatus, UUID actorId, Instant now) {
        return new EventEdition(id, eventId, name, year, period, startDate, endDate, nextStatus, createdBy, actorId, createdAt, now);
    }

    public EventEdition updateDetails(String name, int year, EventPeriod period, LocalDate startDate,
                                      LocalDate endDate, UUID actorId, Instant now) {
        if (status != EventEditionStatus.DRAFT) {
            throw new BusinessException("EVENT_EDITION_NOT_EDITABLE", "Only DRAFT event editions can be edited");
        }
        EventEditionPeriodPolicy.validate(year, period, startDate, endDate);
        return new EventEdition(id, eventId, name, year, period, startDate, endDate, status, createdBy, actorId, createdAt, now);
    }

    public UUID id() {
        return id;
    }

    public UUID eventId() {
        return eventId;
    }

    public String name() {
        return name;
    }

    public int year() {
        return year;
    }

    public EventPeriod period() {
        return period;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public EventEditionStatus status() {
        return status;
    }

    public UUID createdBy() {
        return createdBy;
    }

    public UUID updatedBy() {
        return updatedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private static int validateYear(int year) {
        if (year < 2020 || year > 2100) {
            throw new BusinessException("EVENT_VALIDATION_ERROR", "Edition year is out of institutional range");
        }
        return year;
    }

    static void validateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessException("EVENT_VALIDATION_ERROR", "End date cannot be before start date");
        }
    }
}
