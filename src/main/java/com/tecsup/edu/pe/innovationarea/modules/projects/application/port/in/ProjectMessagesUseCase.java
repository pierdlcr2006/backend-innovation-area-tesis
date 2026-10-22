package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ProjectMessageUpload;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;

import java.util.List;
import java.util.UUID;

public interface ProjectMessagesUseCase {
    ProjectMessage send(UUID projectId, UUID actorId, String body, List<ProjectMessageUpload> files);
    List<ProjectMessage> list(UUID projectId, UUID actorId, UUID afterId, int limit);
    AttachmentDownload download(UUID projectId, UUID actorId, UUID messageId, UUID attachmentId);

    record AttachmentDownload(String fileName, String contentType, byte[] content) {}
}
