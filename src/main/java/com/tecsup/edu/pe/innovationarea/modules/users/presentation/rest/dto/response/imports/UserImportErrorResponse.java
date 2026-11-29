package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error de validacion de una fila del archivo de importacion.")
public record UserImportErrorResponse(
        @Schema(description = "Campo con error.", example = "institutionalEmail")
        String field,

        @Schema(description = "Detalle del error.", example = "El correo esta duplicado dentro del archivo")
        String message
) {
}
