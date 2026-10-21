# Contrato de mentoría docente P2

Todas las rutas llevan el prefijo global `/api`, requieren JWT y devuelven `{ "success": true, "data": ... }`. Este documento complementa y, donde se indica, sustituye el contrato histórico de P1.

## Invitación y aceptación de mentoría (3.2)

- `PUT /api/v1/projects/{projectId}/mentor` con `{ "mentorId": "UUID" }` requiere `PROJECT_MEMBER_MANAGE` y devuelve `MentorAssignmentResponse`. El usuario debe ser un docente activo y no ser el creador del proyecto. Solo puede haber una invitación pendiente por proyecto. **Cambio respecto a P1:** la operación ya no concede acceso inmediatamente.
- `GET /api/v1/mentors/me/assignments` devuelve únicamente las asignaciones del docente autenticado, ordenadas por fecha descendente. Cada registro contiene `id`, `projectId`, `projectName`, `mentorId`, `assignedBy`, `status`, `assignedAt` y `respondedAt`. Estados: `PENDING`, `ACCEPTED`, `REJECTED`, `SUPERSEDED`.
- `POST /api/v1/projects/{projectId}/mentor/accept` y `POST /api/v1/projects/{projectId}/mentor/reject` solo aceptan al docente invitado. Aceptar crea la membresía `MENTOR` activa y sustituye la mentoría anterior; rechazar no concede acceso. Una invitación respondida no puede responderse de nuevo.
- Las mentorías ya activas antes de P2 no se migran a invitaciones ni pierden acceso. Si se acepta un mentor nuevo, la mentoría anterior queda inactiva.
- La notificación `MENTOR_ASSIGNED` ahora significa *invitación pendiente*: `referenceType=MENTOR_ASSIGNMENT`, `referenceId=projectId`. El frontend debe abrir la lista de asignaciones, no el detalle del proyecto, porque aún no hay acceso hasta aceptar.

Los errores de dominio usan `code` y `message` en español. El cuerpo de la respuesta de `PUT /mentor` cambió de `ProjectResponse` a `MentorAssignmentResponse`; los clientes deben actualizar su tipado.

## Ciclo de vida del feedback (4.3)

- `PATCH /api/v1/projects/{projectId}/mentoring/feedback/{feedbackId}` recibe `{ "content": "..." }` (1 a 2000 caracteres) y devuelve el comentario actualizado. Solo el mentor activo autor puede editarlo. Se conserva `createdAt` y se devuelve `editedAt` para mostrar «editado»; no hay límite de 15 minutos.
- `DELETE /api/v1/projects/{projectId}/mentoring/feedback/{feedbackId}` devuelve `204 No Content`. Solo el mentor activo autor puede retirarlo. Es una eliminación lógica: el registro conserva trazabilidad, pero no vuelve a aparecer en el seguimiento ni en el detalle del proyecto, y no cuenta como último feedback del dashboard.
- Un ID de feedback inexistente, ya retirado o de tipo `GENERAL` responde `404`; intentar modificar feedback de otro mentor responde `403`. Ambas escrituras se registran en la línea de tiempo y en auditoría.

## Feedback vinculado a un hito (4.4)

- `POST /api/v1/projects/{projectId}/stages/{stageId}/feedback` admite `application/json` con `{ "content": "..." }` o `multipart/form-data` con `content` y hasta cinco archivos opcionales `files`. Solo un mentor activo puede registrar feedback sobre un hito existente.
- La respuesta `201` es `ProjectCommentResponse` con `stageId` y `attachments`. Cada adjunto es un documento de tipo `EVIDENCE`, cargado mediante el proveedor local/S3 configurado, y conserva `feedbackId` en el listado de documentos del proyecto.
- `GET /api/v1/projects/{projectId}/mentoring` y el detalle del proyecto incluyen esos datos. Al retirar el feedback, el comentario y sus adjuntos dejan de mostrarse en las respuestas, aunque se conserva la auditoría.

## Sesiones de asesoría y actas (6.1–6.3)

- `POST /api/v1/projects/{projectId}/sessions` crea una sesión futura del mentor activo con `startsAt` (ISO 8601 UTC), `durationMinutes` (15–240), `modality` (`ONLINE`, `IN_PERSON`, `HYBRID`), `meetingUrl` (obligatorio salvo modalidad presencial) y `agenda`. Devuelve `201` y notifica a integrantes del proyecto/equipo vinculado. Un mentor no puede tener dos sesiones programadas superpuestas, incluso entre proyectos.
- `GET /api/v1/projects/{projectId}/sessions` muestra calendario y actas al mentor, los integrantes activos y los coordinadores. `GET /api/v1/mentors/me/sessions?from=...&to=...` devuelve las sesiones propias, con `from` inclusivo y `to` exclusivo.
- `PATCH /api/v1/projects/{projectId}/sessions/{sessionId}` reprograma, cancela o finaliza una sesión programada. Puede registrar `attendeeIds` (miembros del proyecto/equipo o el mentor), `minutesText` y `agreements`; `status=DONE` exige acta textual. Los estados finales `DONE` y `CANCELLED` no admiten nuevos cambios.
- `POST /api/v1/projects/{projectId}/sessions/{sessionId}/minutes-file` admite `multipart/form-data` con `file` y, una sola vez antes de finalizar, enlaza el archivo del acta a `minutesDocumentId`. El archivo aparece como documento `REPORT` del proyecto; usa el almacenamiento local/S3 configurado. Puede cargarse después de la hora de inicio mientras la sesión siga `SCHEDULED`.
- La respuesta incluye `startsAt`, `endsAt`, `durationMinutes`, `modality`, `status`, `attendeeIds`, `minutesText`, `agreements`, `minutesDocumentId` y fechas de auditoría. El dashboard del mentor ya calcula `upcomingSessions` para los próximos siete días; `pendingEvaluations` permanece indisponible hasta implementar las evaluaciones.

## Alertas de seguimiento (7.1–7.2)

- `GET /api/v1/mentors/me/alerts` devuelve exclusivamente alertas de las mentorías activas del docente. Cada elemento incluye `projectId`, `projectName`, `type`, `severity`, `days` y `message`. Se ordenan por gravedad (`HIGH`, `MEDIUM`, `LOW`) y días transcurridos.
- `OVERDUE_STAGE` señala un hito sin completar cuya fecha de fin ya pasó; `NO_PROGRESS` compara la última acción de avance del proyecto con siete días; `NO_FEEDBACK` compara el último feedback propio del mentor (o el inicio de la mentoría si aún no existe) con catorce días. Se consideran proyectos en estados activos y la fecha local de Lima para vencimientos.
- Cada día a las 09:00, hora de Lima, un proceso envía a cada mentor como máximo un aviso `PROJECT_DELAY_ALERT` por proyecto, con referencia `PROJECT`. Si existen varias señales, elige la de mayor gravedad. Una verificación transaccional con bloqueo por mentor/proyecto/día evita duplicados incluso si hay más de una instancia. Puede desactivarse con `mentoring.alerts.enabled=false` o ajustar `mentoring.alerts.cron`.
