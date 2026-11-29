package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectMentorFeedbackTest {

    @Test
    void distinguishesMentorFeedbackFromGeneralComments() {
        UserId owner = new UserId(UUID.randomUUID());
        UserId mentor = new UserId(UUID.randomUUID());
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), owner, now);
        project.addMember(mentor, ProjectMemberRole.MENTOR, owner, now);
        project.addComment("Comentario general", owner, now);

        assertThatThrownBy(() -> project.addMentorFeedback("No autorizado", owner, now))
                .isInstanceOf(ProjectAccessDeniedException.class);
        project.addMentorFeedback("Revisar prototipo", mentor, now);

        assertThat(project.comments()).extracting(ProjectComment::kind)
                .containsExactly(ProjectCommentKind.GENERAL, ProjectCommentKind.MENTOR_FEEDBACK);
    }
}
