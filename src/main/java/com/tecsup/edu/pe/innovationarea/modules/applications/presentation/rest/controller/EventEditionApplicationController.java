package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.CreateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyProjectApplicationForEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetApplicationRequirementsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreateInnovationChallengeApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchOpenCallApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchTeacherReferralApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationRequirementsResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper.ApplicationRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/v1/event-editions/{editionId}/applications")
@Tag(name = "Postulaciones", description = "Envio y validacion previa de postulaciones a eventos de innovacion.")
@SecurityRequirement(name = "bearerAuth")
public class EventEditionApplicationController {

    private final CreateProjectApplicationUseCase createProjectApplicationUseCase;
    private final GetMyProjectApplicationForEditionUseCase getMyProjectApplicationForEditionUseCase;
    private final GetApplicationRequirementsUseCase getApplicationRequirementsUseCase;

    public EventEditionApplicationController(CreateProjectApplicationUseCase createProjectApplicationUseCase,
                                             GetMyProjectApplicationForEditionUseCase getMyProjectApplicationForEditionUseCase,
                                             GetApplicationRequirementsUseCase getApplicationRequirementsUseCase) {
        this.createProjectApplicationUseCase = createProjectApplicationUseCase;
        this.getMyProjectApplicationForEditionUseCase = getMyProjectApplicationForEditionUseCase;
        this.getApplicationRequirementsUseCase = getApplicationRequirementsUseCase;
    }

    @GetMapping("/requirements")
    @PreAuthorize("hasAuthority('APPLICATION_CREATE') or (hasAuthority('EVENT_CATALOG_READ') and hasRole('GUEST') and !'TEACHER_REFERRAL'.equalsIgnoreCase(#originType.trim()))")
    @Operation(summary = "Consultar requisitos para postular",
            description = "Valida la edicion y el origen, resuelve la convocatoria o reto abierto y devuelve reglas, limite del equipo, linea de innovacion y formatos de documentos para construir el formulario multi-step.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Requisitos resueltos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Edicion, origen, convocatoria o reto no valido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<ApiResponse<ApplicationRequirementsResponse>> getRequirements(
            @PathVariable UUID editionId,
            @Parameter(description = "Modalidad de postulacion", required = true,
                    schema = @Schema(allowableValues = {"OPEN_CALL", "TEACHER_REFERRAL", "CHALLENGE"}, example = "OPEN_CALL"))
            @RequestParam String originType,
            @Parameter(description = "Convocatoria especifica; normalmente se resuelve automaticamente")
            @RequestParam(required = false) UUID callId,
            @Parameter(description = "Reto elegido; obligatorio cuando hay varios retos abiertos")
            @RequestParam(required = false) UUID challengeId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getApplicationRequirementsUseCase.get(editionId, originType, callId, challengeId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @GetMapping("/open-challenges")
    @PreAuthorize("hasAnyAuthority('EVENT_CATALOG_READ', 'APPLICATION_CREATE')")
    @Operation(summary = "Consultar los retos disponibles de una edición abierta")
    public ApiResponse<List<GetApplicationRequirementsUseCase.ChallengeOption>> openChallenges(@PathVariable UUID editionId) {
        return ApiResponse.ok(getApplicationRequirementsUseCase.listOpenChallenges(editionId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Consultar mi postulacion en una edicion",
            description = "Indica si el participante autenticado ya tiene una postulacion registrada en la edicion.")
    public ResponseEntity<ApiResponse<ProjectApplicationSummaryResponse>> getMineForEdition(
            @PathVariable UUID editionId,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var response = getMyProjectApplicationForEditionUseCase.get(actor.id(), editionId)
                .map(ApplicationRestMapper::toResponse)
                .orElse(null);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping(value = "/pitch-competition/open-call", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Enviar postulacion a una convocatoria de Pitch Competition",
            description = "Crea y envia la postulacion del participante a la convocatoria abierta de la edicion. El archivo inicial debe ser una propuesta PDF o DOCX de hasta 10 MB.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Postulacion enviada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos, equipo, convocatoria o documento no validos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createPitchOpenCall(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreatePitchOpenCallApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/pitch-competition/teacher-referral", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Enviar postulacion referida por un docente",
            description = "Refiere un grupo de estudiantes: el primero de members queda como lider/postulante y el docente autenticado como referente, sin ocupar plaza en el equipo. La propuesta queda preseleccionada. El archivo inicial debe ser PDF o DOCX de hasta 10 MB.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Postulacion referida enviada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos, docente, equipo o documento no validos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createPitchTeacherReferral(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreatePitchTeacherReferralApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/innovation-challenge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(
            summary = "Enviar postulacion a Innovation Challenge con documento de propuesta",
            description = "Registra una postulacion para una edicion abierta de Innovation Challenge. Si hay un solo reto abierto se resuelve automaticamente; si hay varios se debe enviar challengeId. La linea de innovacion se obtiene del reto y el archivo inicial debe ser PDF o DOCX de hasta 10 MB."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Postulacion enviada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos, reto, equipo o documento no validos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createInnovationChallenge(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreateInnovationChallengeApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }
}
