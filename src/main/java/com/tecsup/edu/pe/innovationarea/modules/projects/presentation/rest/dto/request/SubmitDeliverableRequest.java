package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Schema(description = "Envío de un entregable por hito usando un documento ya cargado en el proyecto")
public record SubmitDeliverableRequest(@NotNull UUID documentId) {
}
