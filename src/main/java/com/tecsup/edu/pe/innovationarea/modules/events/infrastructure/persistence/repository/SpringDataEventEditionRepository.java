package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.EventEditionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataEventEditionRepository extends JpaRepository<EventEditionJpaEntity, UUID> {

    boolean existsByEventIdAndYearAndPeriod(UUID eventId, int year, String period);

    boolean existsByEventIdAndYearAndPeriodAndIdNot(UUID eventId, int year, String period, UUID id);

    List<EventEditionJpaEntity> findAllByEventIdOrderByYearDescStartDateDesc(UUID eventId);
}
