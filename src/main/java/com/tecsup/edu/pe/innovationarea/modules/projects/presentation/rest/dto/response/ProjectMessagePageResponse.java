package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record ProjectMessagePageResponse(
        @Schema(description = "Mensajes en orden cronológico ascendente.") List<ProjectMessageResponse> content,
        @Schema(description = "Último ID recibido; se envía como afterId en el siguiente sondeo. Es nulo si no hubo mensajes nuevos.") UUID nextCursor
) {}
