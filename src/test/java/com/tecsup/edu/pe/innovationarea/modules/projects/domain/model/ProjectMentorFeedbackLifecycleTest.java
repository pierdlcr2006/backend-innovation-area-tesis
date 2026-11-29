package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProjectMentorFeedbackLifecycleTest {
    @Test
    void authorCanEditWithMarkerAndSoftDeleteWhileOtherMentorCannot() {
        Instant start = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID(), other = UUID.randomUUID();
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), start);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), start);
        project.addMember(new UserId(other), ProjectMemberRole.MENTOR, new UserId(owner), start);
        project.addMentorFeedback("Texto original", new UserId(mentor), start);
        UUID feedbackId = project.comments().getLast().id();

        assertThrows(BusinessException.class, () -> project.editMentorFeedback(feedbackId, "Otro texto",
                new UserId(other), start.plusSeconds(5)));
        var edited = project.editMentorFeedback(feedbackId, "Texto revisado", new UserId(mentor), start.plusSeconds(20));
        assertEquals(start, edited.createdAt());
        assertEquals(start.plusSeconds(20), edited.editedAt());
        assertEquals("Texto revisado", ProjectApplicationMapper.toResult(project).comments().getFirst().content());

        project.deleteMentorFeedback(feedbackId, new UserId(mentor), start.plusSeconds(30));
        assertTrue(ProjectApplicationMapper.toResult(project).comments().isEmpty());
        assertThrows(ResourceNotFoundException.class, () -> project.deleteMentorFeedback(feedbackId,
                new UserId(mentor), start.plusSeconds(40)));
    }
}
