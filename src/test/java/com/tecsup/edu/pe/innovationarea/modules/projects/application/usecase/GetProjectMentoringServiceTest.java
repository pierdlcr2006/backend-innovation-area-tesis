package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetProjectMentoringServiceTest {

    @Test
    void returnsOnlyMentorFeedbackWithCurrentMentors() {
        UserId owner = new UserId(UUID.randomUUID());
        UserId mentor = new UserId(UUID.randomUUID());
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), owner, now);
        project.addMember(mentor, ProjectMemberRole.MENTOR, owner, now);
        project.addComment("Comentario general", owner, now);
        project.addMentorFeedback("Feedback técnico", mentor, now);
        ProjectRepositoryPort repository = mock(ProjectRepositoryPort.class);
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));

        var result = new GetProjectMentoringService(repository).get(project.id().value());

        assertThat(result.mentors()).hasSize(1);
        assertThat(result.feedback()).hasSize(1);
        assertThat(result.feedback().getFirst().content()).isEqualTo("Feedback técnico");
        assertThat(result.feedback().getFirst().kind()).isEqualTo("MENTOR_FEEDBACK");
    }
}
