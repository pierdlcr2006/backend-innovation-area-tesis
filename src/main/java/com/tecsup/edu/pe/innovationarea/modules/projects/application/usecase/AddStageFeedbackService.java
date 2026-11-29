package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddStageFeedbackCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddStageFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class AddStageFeedbackService implements AddStageFeedbackUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(AddStageFeedbackService.class);
    private final ProjectRepositoryPort projects;
    private final ProjectDocumentStoragePort storage;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final MentorFeedbackNotificationPort notification;
    private final ProjectFeedbackRecipientPort recipients;
    private final Clock clock;

    public AddStageFeedbackService(ProjectRepositoryPort projects, ProjectDocumentStoragePort storage,
                                   ProjectAuditPort audit, ProjectEventPublisherPort events,
                                   MentorFeedbackNotificationPort notification, ProjectFeedbackRecipientPort recipients,
                                   Clock clock) {
        this.projects = projects;
        this.storage = storage;
        this.audit = audit;
        this.events = events;
        this.notification = notification;
        this.recipients = recipients;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectCommentResult add(AddStageFeedbackCommand command) {
        if (command.content() == null || command.content().isBlank() || command.content().length() > 2000) {
            throw new BusinessException("MENTOR_FEEDBACK_INVALID", "El feedback debe tener entre 1 y 2000 caracteres");
        }
        List<UploadProjectDocumentCommand> files = command.files() == null ? List.of() : command.files();
        if (files.size() > 5) {
            throw new BusinessException("MENTOR_FEEDBACK_TOO_MANY_FILES", "Se admiten como máximo cinco adjuntos");
        }
        for (var file : files) {
            ProjectDocumentPolicy.validate(file.fileName(), file.contentType(), file.size());
        }
        var project = projects.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        var feedback = project.addMentorStageFeedback(command.stageId(), command.content(),
                new UserId(command.actorId()), clock.instant());
        List<ProjectDocumentStorageResult> storedFiles = new ArrayList<>();
        try {
            for (var file : files) {
                var stored = storage.store(new ProjectDocumentStorageRequest(command.projectId(), file.fileName(),
                        file.contentType(), file.size(), file.content()));
                storedFiles.add(stored);
                project.addFeedbackAttachment(feedback.id(), stored.fileName(), stored.fileUrl(),
                        stored.contentType(), stored.size(), new UserId(command.actorId()), clock.instant());
            }
            projects.save(project);
        } catch (RuntimeException exception) {
            for (var stored : storedFiles) {
                try {
                    storage.delete(new ProjectDocumentStorageDeleteRequest(command.projectId(),
                            stored.fileName(), stored.fileUrl()));
                } catch (RuntimeException cleanupError) {
                    LOGGER.warn("No se pudo limpiar un adjunto después de fallar el registro del feedback", cleanupError);
                }
            }
            throw exception;
        }
        audit.recordProjectUpdated(command.projectId(), command.actorId());
        events.publishProjectChanged(command.projectId(), "PROJECT_MENTOR_STAGE_FEEDBACK_ADDED");
        var recipientIds = new LinkedHashSet<UUID>();
        project.members().stream().filter(member -> member.active() &&
                (member.role() == ProjectMemberRole.OWNER || member.role() == ProjectMemberRole.MEMBER))
                .map(member -> member.userId().value()).forEach(recipientIds::add);
        recipientIds.addAll(recipients.activeLinkedTeamMemberIds(command.projectId()));
        recipientIds.remove(command.actorId());
        notification.notifyParticipants(command.projectId(), recipientIds, project.name());
        return ProjectApplicationMapper.toResult(project).comments().stream()
                .filter(comment -> comment.id().equals(feedback.id())).findFirst().orElseThrow();
    }
}
