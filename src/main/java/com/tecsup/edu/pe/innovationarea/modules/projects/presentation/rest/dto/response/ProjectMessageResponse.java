package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectMessageResponse(
        @Schema(description = "ID usado como afterId para consultar los mensajes posteriores.") UUID id,
        @Schema(description = "Proyecto de la conversación.") UUID projectId,
        @Schema(description = "Autor del mensaje.") UUID authorId,
        @Schema(description = "Nombre del autor para mostrar en la conversación.") String authorName,
        @Schema(description = "Texto del mensaje.") String text,
        @Schema(description = "Fecha UTC de creación.") Instant createdAt,
        @Schema(description = "Adjuntos descargables solo por participantes autorizados.") List<Attachment> attachments
) {
    public static ProjectMessageResponse from(ProjectMessage message) {
        return new ProjectMessageResponse(message.id(), message.projectId(), message.authorId(), message.authorName(),
                message.body(), message.createdAt(), message.attachments().stream().map(attachment ->
                new Attachment(attachment.id(), attachment.fileName(), attachment.contentType(), attachment.size(),
                        "/api/v1/projects/" + message.projectId() + "/messages/" + message.id()
                                + "/attachments/" + attachment.id())).toList());
    }

    public record Attachment(UUID id, String fileName, String contentType, long size, String downloadPath) {}
}
