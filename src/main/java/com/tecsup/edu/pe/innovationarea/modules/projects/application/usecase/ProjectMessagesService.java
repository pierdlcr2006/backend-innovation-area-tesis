package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ProjectMessageUpload;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ProjectMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageAttachmentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessageAttachment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectMessagesService implements ProjectMessagesUseCase {
    private final ProjectRepositoryPort projects;
    private final ProjectFeedbackRecipientPort teamMembers;
    private final ProjectMessageRepositoryPort messages;
    private final ProjectMessageAttachmentStoragePort storage;
    private final UserLookupPort users;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final Clock clock;

    public ProjectMessagesService(ProjectRepositoryPort projects, ProjectFeedbackRecipientPort teamMembers,
                                  ProjectMessageRepositoryPort messages, ProjectMessageAttachmentStoragePort storage,
                                  UserLookupPort users, ProjectAuditPort audit, ProjectEventPublisherPort events, Clock clock) {
        this.projects = projects;
        this.teamMembers = teamMembers;
        this.messages = messages;
        this.storage = storage;
        this.users = users;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectMessage send(UUID projectId, UUID actorId, String body, List<ProjectMessageUpload> files) {
        ensureParticipant(projectId, actorId);
        var uploads = files == null ? List.<ProjectMessageUpload>of() : files;
        if (uploads.size() > 3) {
            throw new BusinessException("PROJECT_MESSAGE_ATTACHMENTS_LIMIT", "Se admiten como máximo tres adjuntos por mensaje");
        }
        var attachments = new ArrayList<ProjectMessageAttachment>();
        var storedKeys = new ArrayList<String>();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        for (String key : storedKeys) {
                            try {
                                storage.delete(key);
                            } catch (RuntimeException ignored) {
                                // The database rollback remains authoritative; failed cleanup can be retried operationally.
                            }
                        }
                    }
                }
            });
        }
        for (var file : uploads) {
            byte[] content = file.content();
            String fileName = safeName(file.fileName());
            ProjectDocumentPolicy.validate(fileName, file.contentType(), content == null ? 0 : content.length);
            String key = storage.store(projectId, fileName, file.contentType(), content);
            storedKeys.add(key);
            attachments.add(new ProjectMessageAttachment(UUID.randomUUID(), fileName,
                    file.contentType(), content.length, key));
        }
        var message = new ProjectMessage(UUID.randomUUID(), projectId, actorId, null, body,
                clock.instant(), attachments);
        var saved = messages.save(message);
        audit.recordProjectUpdated(projectId, actorId);
        events.publishProjectChanged(projectId, "PROJECT_MESSAGE_CREATED");
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMessage> list(UUID projectId, UUID actorId, UUID afterId, int limit) {
        if (limit < 1 || limit > 100) {
            throw new BusinessException("PROJECT_MESSAGE_LIMIT_INVALID", "El límite debe estar entre 1 y 100");
        }
        ensureParticipant(projectId, actorId);
        return messages.list(projectId, afterId, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentDownload download(UUID projectId, UUID actorId, UUID messageId, UUID attachmentId) {
        ensureParticipant(projectId, actorId);
        var message = messages.findById(projectId, messageId)
                .orElseThrow(() -> new BusinessException("PROJECT_MESSAGE_NOT_FOUND", "No existe el mensaje en este proyecto"));
        var attachment = message.attachments().stream().filter(item -> item.id().equals(attachmentId)).findFirst()
                .orElseThrow(() -> new BusinessException("PROJECT_MESSAGE_ATTACHMENT_NOT_FOUND", "No existe el adjunto en este mensaje"));
        return new AttachmentDownload(attachment.fileName(), attachment.contentType(), storage.read(attachment.storageKey()));
    }

    private void ensureParticipant(UUID projectId, UUID actorId) {
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (users.isActiveTeacher(actorId)) {
            if (!project.hasActiveMember(new UserId(actorId), ProjectMemberRole.MENTOR)) {
                throw new ProjectAccessDeniedException("Solo el mentor activo puede consultar la conversación como docente");
            }
            return;
        }
        boolean projectMember = project.members().stream()
                .anyMatch(member -> member.active() && member.userId().value().equals(actorId));
        if (!projectMember && !java.util.Optional.ofNullable(teamMembers.activeLinkedTeamMemberIds(projectId))
                .orElseGet(java.util.Set::of).contains(actorId)) {
            throw new ProjectAccessDeniedException("Solo el mentor activo o los integrantes del proyecto y sus equipos pueden enviar mensajes");
        }
    }

    private static String safeName(String original) {
        String name = original == null ? "" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).trim();
        if (name.isEmpty() || name.length() > 255) {
            throw new BusinessException("PROJECT_MESSAGE_FILENAME_INVALID", "El nombre del adjunto debe tener entre 1 y 255 caracteres");
        }
        return name;
    }
}
