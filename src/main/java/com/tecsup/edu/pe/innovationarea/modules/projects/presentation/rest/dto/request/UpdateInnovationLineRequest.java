package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos modificables de una linea; el codigo permanece estable porque puede estar referenciado por proyectos y postulaciones")
public record UpdateInnovationLineRequest(
        @Schema(description = "Nombre visible de la linea", example = "Tecnologias sostenibles")
        @NotBlank @Size(max = 160) String name,
        @Schema(description = "Descripcion de su alcance", example = "Soluciones con impacto ambiental medible")
        @Size(max = 500) String description,
        @Schema(description = "Indica si la linea se ofrece para nuevas postulaciones", example = "true")
        @NotNull Boolean active
) {
}
