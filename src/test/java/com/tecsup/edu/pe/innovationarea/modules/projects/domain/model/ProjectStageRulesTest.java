package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectStageRulesTest {

    @Test
    void preventsDuplicateOrderAndCompletingTwice() {
        UserId owner = new UserId(UUID.randomUUID());
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), LocalDate.parse("2026-10-01"),
                LocalDate.parse("2026-12-31"), Set.of(), owner, now);
        project.addStage("Hito 1", null, LocalDate.parse("2026-10-15"), null, 0, owner, now);

        assertThatThrownBy(() -> project.addStage("Hito 2", null, null, null, 0, owner, now))
                .isInstanceOf(BusinessException.class);
        UUID stageId = project.stages().getFirst().id();
        project.completeStage(stageId, owner, now);
        assertThatThrownBy(() -> project.completeStage(stageId, owner, now.plusSeconds(60)))
                .isInstanceOf(BusinessException.class);
    }
}
