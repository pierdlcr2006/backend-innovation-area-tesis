package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class ManageMentorFeedbackService implements ManageMentorFeedbackUseCase {
    private final ProjectRepositoryPort projects;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final Clock clock;

    public ManageMentorFeedbackService(ProjectRepositoryPort projects, ProjectAuditPort audit,
                                       ProjectEventPublisherPort events, Clock clock) {
        this.projects = projects;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectCommentResult edit(UUID projectId, UUID feedbackId, UUID actorId, String content) {
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        var feedback = project.editMentorFeedback(feedbackId, content, new UserId(actorId), clock.instant());
        projects.save(project);
        audit.recordProjectUpdated(projectId, actorId);
        events.publishProjectChanged(projectId, "PROJECT_MENTOR_FEEDBACK_UPDATED");
        return ProjectApplicationMapper.toResult(project).comments().stream()
                .filter(comment -> comment.id().equals(feedback.id())).findFirst().orElseThrow();
    }

    @Override
    @Transactional
    public void delete(UUID projectId, UUID feedbackId, UUID actorId) {
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        project.deleteMentorFeedback(feedbackId, new UserId(actorId), clock.instant());
        projects.save(project);
        audit.recordProjectUpdated(projectId, actorId);
        events.publishProjectChanged(projectId, "PROJECT_MENTOR_FEEDBACK_REMOVED");
    }
}
