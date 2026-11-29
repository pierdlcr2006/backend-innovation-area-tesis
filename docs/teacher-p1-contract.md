# Contrato de API docente P1 para revisión con frontend

Todas las rutas siguientes usan el prefijo global `/api`. Requieren JWT y rol `TEACHER`, salvo las operaciones de postulación/proyecto que también sirven a otros roles según sus permisos. Las respuestas se envuelven en `ApiResponse` (`data`).

Los JWT ya emitidos conservan sus permisos hasta expirar; por eso los endpoints institucionales de revisión y administración niegan el rol `TEACHER` aunque el token antiguo todavía incluya un permiso retirado por migración. Se recomienda renovar la sesión tras desplegar P1 para que `/api/v1/auth/me` refleje los permisos actuales.

## Referidos

- `GET /api/v1/applications/referrals/me?status=&page=0&size=20`: `data` es una página con `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`. Cada fila conserva el contrato `ProjectApplicationSummaryResponse`, incluyendo `originType`, `status`, `applicantName`, `memberCount`, `documentCount` y `availableActions`. El servidor filtra exclusivamente por `teacherReferrerUserId` del JWT y `TEACHER_REFERRAL`.
- `GET /api/v1/applications/referrals/{applicationId}`: `data` es `ProjectApplicationResponse`, con `members`, `documents`, `reviews` y `teacherReferrerUserId`. Un referido ajeno responde 404.
- `PATCH /api/v1/applications/{applicationId}`, `POST .../resubmit` y `POST .../withdraw`/`DELETE /api/v1/applications/{applicationId}`: el referente puede usar las mismas operaciones que el postulante. Los nuevos referidos comienzan en `SUBMITTED`; editar se permite en `SUBMITTED` y `OBSERVED`, reenviar exige una corrección posterior a la observación y retirar solo se permite en `SUBMITTED`. Los referidos históricos que ya estén `PRE_SELECTED` mantienen ese estado.
- Cada cambio de estado notifica al postulante y al referente distinto con `APPLICATION_STATUS`, `referenceType=APPLICATION`, `referenceId=applicationId`, mensaje en español y comentario de observación cuando corresponde. `REFERRAL_STATUS` está reservado como tipo configurable, sin aviso duplicado hasta acordar si sustituirá `APPLICATION_STATUS` en frontend.

## Mentoría

- `GET /api/v1/mentors/me/projects`: lista `MentorProjectOverviewResponse` solo para asignaciones `MENTOR` activas. Campos: `projectId`, `projectName`, `status`, `completedPercentage` (entero 0–100), `totalStages`, `completedStages`, `overdueStages`, `upcomingStages` (siguientes 7 días), `nextDueDate`, `lastFeedback`, `lastFeedbackAt`, `teamId`, `teamName`, `updatedAt`.
- `GET /api/v1/mentors/me/dashboard`: `activeProjects` (número); `upcomingDeliveries` (`projectId`, `projectName`, `nextDueDate`, `upcomingStages`); `alerts` (`projectId`, `projectName`, `overdueStages`). `upcomingSessions` y `pendingEvaluations` son `null` hasta P2 y figuran en `unavailableMetrics`; no se presentan como cero.
- `GET /api/v1/projects?mentorId=...`: si el actor es docente, el servidor ignora el `mentorId` ajeno y fuerza su propio ID. Los detalles y subrecursos de proyecto exigen mentoría activa. `PATCH /api/v1/projects/{projectId}/stages/{stageId}/complete` acepta al mentor activo con `PROJECT_STAGE_COMPLETE`; registra la finalización, no una segunda validación.

## Notificaciones

`GET /api/v1/notifications/preferences` y `PUT /api/v1/notifications/preferences/{eventType}` aceptan `APPLICATION_STATUS`, `TEAM_INVITATION`, `PROJECT_FEEDBACK`, `MENTOR_ASSIGNED`, `DELIVERABLE_SUBMITTED`, `SESSION_SCHEDULED`, `SESSION_REMINDER`, `PROJECT_DELAY_ALERT` y `REFERRAL_STATUS`. La asignación actual emite `MENTOR_ASSIGNED` con `referenceType=PROJECT` y `referenceId=projectId`. Los tipos vinculados a entregables, sesiones y alertas automáticas tienen productor pendiente de P2/P3; sus preferencias ya se pueden guardar. Cada aviso existente y emitido se puede abrir usando `referenceType` y `referenceId`.

Antes de iniciar P2/P3, confirmar con frontend los nombres/campos de este contrato, especialmente `mentorId` frente a `mentorUserId`, la semántica de `REFERRAL_STATUS`, los detalles de sesiones y la diferencia entre documento y entregable.

### Bandeja paginada de asignaciones

`GET /v1/mentors/me/assignments/page` requiere rol docente y devuelve únicamente sus invitaciones dentro de `PageResponse`. Parámetros opcionales: `q` (nombre del proyecto, máximo 120 caracteres, sin distinguir tildes o mayúsculas), `status`, `assignmentId` (UUID para enlaces directos), `page` (desde 0, por defecto 0) y `size` (1–50, por defecto 10). El servidor ordena las pendientes primero y luego por fecha descendente e identificador. Una página fuera del rango se ajusta a la última. Los filtros inválidos devuelven un error y los identificadores ajenos no devuelven registros. El listado anterior sigue disponible. El modal utiliza el mismo registro autorizado con sus fechas y estado. El cambio no requiere migración.

Verificación: pruebas de servicio para búsqueda, orden, estado, límites y aislamiento por docente. Validación local del contrato con dos páginas de tamaño 1 y búsqueda textual desde la interfaz.

### Vista previa de la invitación

`GET /api/v1/mentors/me/assignments/{assignmentId}/project` devuelve `summary` (resumen ejecutivo, puede ser nulo). `GET /api/v1/mentors/me/assignments/{assignmentId}/project/cover` devuelve la portada JPEG específica del proyecto sin caché. Requieren rol docente y una asignación propia de un proyecto no eliminado, en cualquier estado. Devuelven 404 para invitaciones ajenas o inexistentes y, en la ruta de portada, si el proyecto no tiene una imagen. La vista previa no habilita acceso a los demás recursos del proyecto antes de aceptar. No requiere migración.

Verificación: la vista previa conserva portada y resumen tras el rechazo, con prueba de servicio para el docente asignado y el acceso ajeno.

### Adjuntos y diagnóstico orientativo

- `GET /api/v1/applications/referrals/{referralId}/documents/{documentId}` devuelve el archivo binario con su tipo y nombre desde el proveedor configurado (local o S3).
- `POST /api/v1/applications/referrals/{referralId}/documents/{documentId}/ai-review` analiza el texto de PDF o DOCX con Gemini. Devuelve `verdict` (`MAL`, `NECESITA_MEJORA` o `LISTO`), `summary`, hasta cinco `findings` con `severity` (`ERROR`, `MEJORA` o `VERIFICAR`), `quote` literal cuando se puede confirmar en el texto, `issue` y `correction` y `partial` si se usaron solo los primeros 18 000 caracteres. Es orientativo y no cambia el estado ni la evaluación oficial. Un archivo ilegible, un formato no admitido o una falla del proveedor devuelve un mensaje para el docente.
- Ambos endpoints requieren rol docente, `APPLICATION_READ_OWN`, titularidad del referido y pertenencia del documento al registro. El backend responde 404 para referidos ajenos o adjuntos que no pertenecen al referido. No requiere migración.
