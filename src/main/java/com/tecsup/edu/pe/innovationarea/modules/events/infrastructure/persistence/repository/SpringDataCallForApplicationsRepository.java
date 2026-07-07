package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.CallForApplicationsJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SpringDataCallForApplicationsRepository extends JpaRepository<CallForApplicationsJpaEntity, UUID> {

    List<CallForApplicationsJpaEntity> findAllByEditionIdOrderByStartDateDesc(UUID editionId);

    boolean existsByEditionIdAndStatus(UUID editionId, String status);

    @Query("""
            SELECT COUNT(call) > 0
              FROM CallForApplicationsJpaEntity call
             WHERE call.editionId = :editionId
               AND (:excludedCallId IS NULL OR call.id <> :excludedCallId)
               AND call.startDate <= :endDate
               AND call.endDate >= :startDate
            """)
    boolean existsOverlappingByEditionIdExcludingId(@Param("editionId") UUID editionId,
                                                    @Param("excludedCallId") UUID excludedCallId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);
}
