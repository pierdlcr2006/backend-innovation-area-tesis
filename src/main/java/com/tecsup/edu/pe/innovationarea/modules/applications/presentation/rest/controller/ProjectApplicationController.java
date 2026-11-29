package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyApplicationHistoryUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ListMyProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReviewProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ResubmitProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UpdateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UploadApplicationDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.WithdrawProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.ReviewProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.UpdateProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper.ApplicationRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/applications")
@Tag(name = "Postulaciones", description = "Consulta, edicion, documentos, retiro y evaluacion de postulaciones.")
@SecurityRequirement(name = "bearerAuth")
public class ProjectApplicationController {

    private final GetProjectApplicationUseCase getProjectApplicationUseCase;
    private final GetMyProjectApplicationUseCase getMyProjectApplicationUseCase;
    private final GetMyApplicationHistoryUseCase getMyApplicationHistoryUseCase;
    private final GetMyReferralsUseCase getMyReferralsUseCase;
    private final GetMyReferralUseCase getMyReferralUseCase;
    private final SearchProjectApplicationsUseCase searchProjectApplicationsUseCase;
    private final ListMyProjectApplicationsUseCase listMyProjectApplicationsUseCase;
    private final UpdateProjectApplicationUseCase updateProjectApplicationUseCase;
    private final ReviewProjectApplicationUseCase reviewProjectApplicationUseCase;
    private final ResubmitProjectApplicationUseCase resubmitProjectApplicationUseCase;
    private final WithdrawProjectApplicationUseCase withdrawProjectApplicationUseCase;
    private final UploadApplicationDocumentUseCase uploadApplicationDocumentUseCase;

    public ProjectApplicationController(GetProjectApplicationUseCase getProjectApplicationUseCase,
                                        GetMyProjectApplicationUseCase getMyProjectApplicationUseCase,
                                        GetMyApplicationHistoryUseCase getMyApplicationHistoryUseCase,
                                        GetMyReferralsUseCase getMyReferralsUseCase,
                                        GetMyReferralUseCase getMyReferralUseCase,
                                        SearchProjectApplicationsUseCase searchProjectApplicationsUseCase,
                                        ListMyProjectApplicationsUseCase listMyProjectApplicationsUseCase,
                                        UpdateProjectApplicationUseCase updateProjectApplicationUseCase,
                                        ReviewProjectApplicationUseCase reviewProjectApplicationUseCase,
                                        ResubmitProjectApplicationUseCase resubmitProjectApplicationUseCase,
                                        WithdrawProjectApplicationUseCase withdrawProjectApplicationUseCase,
                                        UploadApplicationDocumentUseCase uploadApplicationDocumentUseCase) {
        this.getProjectApplicationUseCase = getProjectApplicationUseCase;
        this.getMyProjectApplicationUseCase = getMyProjectApplicationUseCase;
        this.getMyApplicationHistoryUseCase = getMyApplicationHistoryUseCase;
        this.getMyReferralsUseCase = getMyReferralsUseCase;
        this.getMyReferralUseCase = getMyReferralUseCase;
        this.searchProjectApplicationsUseCase = searchProjectApplicationsUseCase;
        this.listMyProjectApplicationsUseCase = listMyProjectApplicationsUseCase;
        this.updateProjectApplicationUseCase = updateProjectApplicationUseCase;
        this.reviewProjectApplicationUseCase = reviewProjectApplicationUseCase;
        this.resubmitProjectApplicationUseCase = resubmitProjectApplicationUseCase;
        this.withdrawProjectApplicationUseCase = withdrawProjectApplicationUseCase;
        this.uploadApplicationDocumentUseCase = uploadApplicationDocumentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW') and !hasRole('TEACHER')")
    @Operation(summary = "Listar y filtrar postulaciones para revision",
            description = "Devuelve una pagina con nombres del evento, edicion, convocatoria o reto, postulante, conteos y estado. Combina libremente texto, estado, modalidad, edicion, convocatoria, reto, sede y linea de innovacion.")
    public ResponseEntity<ApiResponse<PageResponse<ProjectApplicationSummaryResponse>>> search(
            @Parameter(description = "Busca en titulo, solucion y nombre del postulante") @RequestParam(required = false) String q,
            @Parameter(description = "Estado de la postulacion", schema = @Schema(allowableValues = {
                    "DRAFT", "SUBMITTED", "UNDER_REVIEW", "OBSERVED", "PRE_SELECTED", "ACCEPTED", "REJECTED", "WITHDRAWN", "CONVERTED_TO_PROJECT"
            })) @RequestParam(required = false) String status,
            @Parameter(description = "Modalidad de origen", schema = @Schema(allowableValues = {
                    "OPEN_CALL", "TEACHER_REFERRAL", "CHALLENGE"
            })) @RequestParam(required = false) String originType,
            @RequestParam(required = false) UUID eventEditionId,
            @RequestParam(required = false) UUID callId,
            @RequestParam(required = false) UUID challengeId,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String innovationLineCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = searchProjectApplicationsUseCase.search(ApplicationRestMapper.toQuery(q, status, originType,
                eventEditionId, callId, challengeId, campusCode, innovationLineCode, page, size));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toPageResponse(result)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Listar mis postulaciones",
            description = "Devuelve los resúmenes propios en orden descendente de creación. Para tablas grandes usa /me/history con paginación.")
    public ResponseEntity<ApiResponse<List<ProjectApplicationSummaryResponse>>> listMine(@AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listMyProjectApplicationsUseCase.listByApplicant(actor.id()).stream()
                .map(ApplicationRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/me/history")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Ver el historial de mis postulaciones",
            description = "Devuelve una pagina ordenada desde la postulacion mas reciente, enriquecida con evento, edicion, convocatoria o reto y las acciones que la interfaz puede habilitar segun el estado.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Historial recuperado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Estado o paginacion no validos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<ApiResponse<PageResponse<ProjectApplicationSummaryResponse>>> history(
            @Parameter(description = "Filtra por un estado del ciclo de vida", schema = @Schema(allowableValues = {
                    "DRAFT", "SUBMITTED", "UNDER_REVIEW", "OBSERVED", "PRE_SELECTED", "ACCEPTED", "REJECTED", "WITHDRAWN", "CONVERTED_TO_PROJECT"
            })) @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getMyApplicationHistoryUseCase.get(
                ApplicationRestMapper.toHistoryQuery(actor.id(), status, page, size));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toPageResponse(result)));
    }

    @GetMapping("/referrals/me")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Listar mis postulaciones referidas",
            description = "Devuelve exclusivamente los referidos cuyo docente referente es el usuario autenticado. "
                    + "Incluye paginación, estado, datos de la convocatoria y availableActions para habilitar edición, reenvío o retiro según el ciclo de vida.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Referidos recuperados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Estado o paginación no válidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Se requiere rol docente")
    })
    public ResponseEntity<ApiResponse<PageResponse<ProjectApplicationSummaryResponse>>> myReferrals(
            @Parameter(description = "Estado del referido; omitir para obtener todos los estados") @RequestParam(required = false) String status,
            @Parameter(description = "Página desde cero") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de elementos, máximo 100") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getMyReferralsUseCase.get(new GetMyReferralsQuery(actor.id(), status, page, size));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toPageResponse(result)));
    }

    @GetMapping("/referrals/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Ver el detalle de mi referido",
            description = "Entrega la propuesta, integrantes, documentos y revisiones con observaciones. "
                    + "Solo el docente referente asignado a esta postulación de tipo TEACHER_REFERRAL puede consultarla.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Detalle del referido recuperado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Se requiere rol docente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Referido no encontrado o ajeno al docente")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> myReferral(
            @PathVariable UUID applicationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getMyReferralUseCase.getById(applicationId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @GetMapping("/me/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Ver el detalle de mi postulacion",
            description = "Devuelve campos de la propuesta, estado, integrantes, documentos y revisiones. Solo el postulante o el docente referente puede consultarla.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Detalle recuperado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "La postulacion no pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> getMine(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getMyProjectApplicationUseCase.getById(applicationId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/{applicationId:[0-9a-fA-F\\-]{36}}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Adjuntar un documento a mi postulacion",
            description = "Agrega un anexo o evidencia a una postulacion editable. PROPOSAL agrega una versión PDF o DOCX a una postulación observada y conserva los archivos anteriores. Limite: 10 MB. ANNEX admite PDF, DOCX y XLSX; EVIDENCE admite PDF, PNG y JPEG.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Documento almacenado y asociado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Archivo vacio, formato no permitido o postulacion no editable"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "La postulacion no pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "413", description = "Archivo demasiado grande")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> uploadDocument(
            @PathVariable UUID applicationId,
            @Parameter(description = "Tipo logico del documento", required = true,
                    schema = @Schema(allowableValues = {"ANNEX", "EVIDENCE", "PROPOSAL"}, example = "ANNEX"))
            @RequestParam String documentType,
            @Parameter(description = "Archivo compatible con el tipo indicado", required = true)
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = uploadApplicationDocumentUseCase.upload(
                ApplicationRestMapper.toCommand(applicationId, file, documentType, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @GetMapping("/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW') and !hasRole('TEACHER')")
    @Operation(summary = "Ver detalle de una postulacion para evaluacion",
            description = "Muestra propuesta, integrantes, documentos y todas las decisiones de revision, incluidas observaciones y reenvios.")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> get(@PathVariable UUID applicationId) {
        var result = getProjectApplicationUseCase.getById(applicationId);
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PatchMapping("/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Editar mi postulacion",
            description = "Actualiza la propuesta y sus integrantes mientras permanece en SUBMITTED u OBSERVED. Conserva al postulante original y vuelve a validar usuarios activos y limite del equipo.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Postulacion actualizada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Campos, integrantes o estado no validos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "La postulacion no pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> update(@PathVariable UUID applicationId,
                                                                          @Valid @RequestBody UpdateProjectApplicationRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateProjectApplicationUseCase.update(ApplicationRestMapper.toCommand(applicationId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/review")
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW') and !hasRole('TEACHER') and (#request.decision == null or ((#request.decision.toUpperCase() != 'ACCEPTED' or hasAuthority('APPLICATION_ACCEPT')) and (#request.decision.toUpperCase() != 'REJECTED' or hasAuthority('APPLICATION_REJECT'))))")
    @Operation(summary = "Cambiar estado u observar una postulacion",
            description = "Registra la decision en el historial de revision y notifica al postulante tras confirmar la transaccion. OBSERVED exige un comentario y permite corregir y reenviar; los demas estados siguen el flujo de evaluacion.")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> review(@PathVariable UUID applicationId,
                                                                          @Valid @RequestBody ReviewProjectApplicationRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = reviewProjectApplicationUseCase.review(ApplicationRestMapper.toCommand(applicationId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/resubmit")
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Reenviar mi postulacion observada",
            description = "Cambia OBSERVED a SUBMITTED cuando el postulante ya corrigio la propuesta o adjunto un documento despues de la ultima observacion. Revalida integrantes activos, limite de equipo y documento de propuesta.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Postulacion reenviada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No esta observada o falta corregirla"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "No pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> resubmit(@PathVariable UUID applicationId,
                                                                            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = resubmitProjectApplicationUseCase.resubmit(ApplicationRestMapper.toCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/withdraw")
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Retirar mi postulacion",
            description = "Realiza un retiro logico: cambia el estado de SUBMITTED a WITHDRAWN sin eliminar el expediente, integrantes, documentos ni trazabilidad. No se permite retirar una postulacion que ya entro en revision.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Postulacion retirada y conservada en el historial"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "El estado actual no permite el retiro"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "La postulacion no pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> withdraw(@PathVariable UUID applicationId,
                                                                            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = withdrawProjectApplicationUseCase.withdraw(ApplicationRestMapper.toCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Retirar mi postulacion mediante borrado logico",
            description = "Alternativa REST al endpoint /withdraw. No elimina filas ni archivos: cambia el estado a WITHDRAWN y mantiene el expediente disponible en el historial.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Postulacion retirada logicamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "El estado actual no permite el retiro"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticacion requerida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "La postulacion no pertenece al usuario"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> withdrawByDelete(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = withdrawProjectApplicationUseCase.withdraw(ApplicationRestMapper.toCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }
}
