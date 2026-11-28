# Contrato de mentoría docente P2

## Mis proyectos asesorados

- `GET /api/v1/mentors/me/projects/page` lista únicamente mentorías activas del docente autenticado. Requiere rol `TEACHER` y permiso `PROJECT_READ`. `q` busca coincidencias parciales en el proyecto o equipo, sin distinguir mayúsculas ni tildes, y admite hasta 120 caracteres. `status` aplica el estado del proyecto. Ambos filtros se aplican antes de paginar.
- `page` comienza en 0 y `size` admite de 1 a 50, con 4 como valor predeterminado. La respuesta incluye `content`, `page`, `size`, `totalElements`, `totalPages`, `first` y `last`. Mantiene el orden por actualización descendente e identificador. Si la página queda fuera del rango, devuelve la última disponible.
- La API devuelve 400 para filtros o parámetros inválidos. Las validaciones de rango y longitud usan `MENTOR_PROJECT_FILTER_INVALID`. Se conserva la ruta histórica `GET /api/v1/mentors/me/projects` para los consumidores del listado completo. No requiere migraciones.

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
- `POST /api/v1/projects/{projectId}/sessions/{sessionId}/minutes-file` admite `multipart/form-data` con `file` y, una sola vez en una sesión programada o realizada, enlaza el archivo del acta a `minutesDocumentId`. El archivo aparece como documento `REPORT` del proyecto; usa el almacenamiento local/S3 configurado. Después de cerrar la sesión, la carga conserva el estado `DONE`, el acta textual y los acuerdos.
- La respuesta incluye `startsAt`, `endsAt`, `durationMinutes`, `modality`, `status`, `attendeeIds`, `minutesText`, `agreements`, `minutesDocumentId` y fechas de auditoría. El dashboard del mentor calcula `upcomingSessions` para los próximos siete días.

## Entregables y evaluaciones por rúbrica (5.1–5.3)

- `GET /api/v1/projects/{projectId}/deliverables/page` aplica `q` y `status` antes de paginar. Recibe `page` desde cero y `size` entre 1 y 50 (por defecto 0 y 4). Devuelve `content`, `page`, `size`, `totalElements`, `totalPages`, `first` y `last`. Si se solicita una página fuera del rango, devuelve la última disponible. `containing` permite abrir la página del UUID enlazado cuando está entre los resultados. Aplica el mismo permiso del listado y responde con `400 DELIVERABLE_PAGE_INVALID` para parámetros inválidos. Sin migraciones. `ManageDeliverablesServiceTest` verifica el orden, el total filtrado y la localización del entregable enlazado.
- El listado admite los filtros opcionales `q` y `status`. `q` busca coincidencias parciales en el nombre del hito o del archivo, sin distinguir mayúsculas ni tildes, con un máximo de 120 caracteres. `status` admite `PENDING`, `SUBMITTED`, `APPROVED` y `CHANGES_REQUESTED`. El servidor combina ambos filtros y devuelve los resultados en el orden de los hitos. Una búsqueda demasiado larga o un estado inválido devuelve `400 DELIVERABLE_FILTER_INVALID`. El acceso conserva el permiso `PROJECT_READ` y la autorización sobre el proyecto. El cambio no requiere migraciones.
- `ManageDeliverablesServiceTest` cubre la búsqueda por hito y archivo, la combinación con el estado y la inclusión de hitos sin entrega. `TeacherMentorApiTest` verifica las restricciones de acceso del perfil docente.
- `GET /api/v1/projects/{projectId}/deliverables` devuelve un entregable por cada hito, incluso antes del primer envío (`PENDING`). El `id` del entregable coincide con el `stageId`, y la respuesta incluye `stageName`, `dueDate`, `rubricId`, `revision`, estado, metadatos del documento presentado y `latestEvaluation` con nota/comentarios del mentor cuando existe. Los documentos del proyecto siguen siendo un recurso separado: primero se cargan con `POST /api/v1/projects/{projectId}/documents/upload`.
- `POST /api/v1/projects/{projectId}/deliverables/{deliverableId}/submit` recibe `{ "documentId": "UUID" }`. Solo un integrante activo del proyecto o equipo vinculado puede enviar un documento del mismo proyecto mientras el hito esté abierto. Se permite `PENDING → SUBMITTED` y `CHANGES_REQUESTED → SUBMITTED`; se incrementa `revision`, se registra en la línea de tiempo y se notifica `DELIVERABLE_SUBMITTED` al mentor.
- `GET /api/v1/rubrics/{rubricId}` devuelve criterios, pesos porcentuales y nota máxima. La rúbrica general inicial tiene tres criterios de 40 %, 35 % y 25 %, cada uno sobre 10.
- `POST /api/v1/projects/{projectId}/deliverables/{deliverableId}/evaluations` recibe `rubricId`, `decision` (`APPROVED` o `CHANGES_REQUESTED`), `generalComment` y `criteria: [{criterionId, score, comment}]`. Solo el mentor activo puede evaluar `SUBMITTED`. Deben estar todos los criterios sin repetir, cada nota entre 0 y su máximo, con hasta dos decimales; `totalScore` sobre 10 se calcula en el servidor. La evaluación conserva el documento y la revisión evaluados, se audita en la línea de tiempo y avisa `PROJECT_FEEDBACK` al equipo.
- `GET /api/v1/mentors/me/evaluations?projectId=&page=0&size=20` devuelve solo evaluaciones propias, paginadas. `pendingEvaluations` del dashboard cuenta entregables `SUBMITTED` de mentorías activas. No se puede eliminar un documento vinculado a una entrega o evaluación histórica.

## Alertas de seguimiento (7.1–7.2)

- `GET /api/v1/mentors/me/alerts` devuelve exclusivamente alertas de las mentorías activas del docente. Cada elemento incluye `projectId`, `projectName`, `type`, `severity`, `days` y `message`. Se ordenan por gravedad (`HIGH`, `MEDIUM`, `LOW`) y días transcurridos.
- `OVERDUE_STAGE` señala un hito sin completar cuya fecha de fin ya pasó; `NO_PROGRESS` compara la última acción de avance del proyecto con siete días; `NO_FEEDBACK` compara el último feedback propio del mentor (o el inicio de la mentoría si aún no existe) con catorce días. Se consideran proyectos en estados activos y la fecha local de Lima para vencimientos.
- Cada día a las 09:00, hora de Lima, un proceso envía a cada mentor como máximo un aviso `PROJECT_DELAY_ALERT` por proyecto, con referencia `PROJECT`. Si existen varias señales, elige la de mayor gravedad. Una verificación transaccional con bloqueo por mentor/proyecto/día evita duplicados incluso si hay más de una instancia. Puede desactivarse con `mentoring.alerts.enabled=false` o ajustar `mentoring.alerts.cron`.

## Dashboard operativo del docente

`GET /api/v1/mentors/me/dashboard` conserva las métricas del contrato anterior y añade el objeto `work`.

| Campo | Selección del servidor |
| --- | --- |
| `nextSession` | Primera sesión futura programada del docente en una mentoría activa. Incluye identificadores de sesión y proyecto, nombre, inicio y modalidad. |
| `pendingEvaluation` | Entregable `SUBMITTED` más antiguo en una mentoría activa. Incluye identificadores de entregable y proyecto, nombre del proyecto e hito y fecha de envío. |
| `pendingInvitation` | Invitación `PENDING` más antigua dirigida al docente. Incluye su identificador y nombre del proyecto. |
| `overdueMilestone` | Hito incompleto con fecha límite más antigua anterior a hoy en una mentoría activa y un proyecto vigente. |
| `upcomingMilestones` | Hasta cinco hitos incompletos desde hoy, ordenados por fecha límite e identificador. Cada uno incluye identificadores, nombres de hito y proyecto y fecha límite. |

Los elementos individuales sin resultado son `null` y la colección sin resultados es `[]`. El servidor calcula el día en `America/Lima` y obtiene el docente de la sesión autenticada. La ruta requiere rol `TEACHER` y permiso `PROJECT_READ`. La consulta no recibe filtros de usuario, límites ni orden desde el navegador.

### Portadas de asesoría en Docker

- `GET /api/v1/mentors/me/dashboard/projects/{projectId}/cover` requiere rol docente, permiso de lectura y mentoría activa de ese proyecto. Devuelve `<projectId>.jpg` si existe y es válido. En otro caso devuelve `default.jpg`.
- `GET /api/v1/mentors/me/dashboard/cover` devuelve `agenda.jpg` a docentes con permiso de lectura. El dashboard usa esta portada independiente cuando `nextSession` es `null`. Si hay una próxima asesoría, utiliza la ruta de portada del proyecto.
- El éxito es `200 image/jpeg` con `Cache-Control: no-store`. Un UUID inválido responde `400`, el acceso denegado responde `403` y la falta de archivo válido responde `404`. El backend limita cada JPEG a 2 MiB y resuelve los nombres en el directorio local configurado mediante `MENTOR_DASHBOARD_COVER_ROOT`.
- Docker Compose monta `mentor_dashboard_covers` en `/app/data/mentor-dashboard-covers` como solo lectura. Para provisionar una instancia nueva, cargar `agenda.jpg` y `default.jpg` en ese volumen con un contenedor auxiliar con permiso de escritura. El nombre real del volumen incluye el prefijo del proyecto de Compose. Esta instancia local ya contiene los dos JPEG. Las portadas no requieren migraciones ni peticiones a servicios externos.

Verificado con la suite Maven, Playwright en escritorio y móvil y el backend local conectado a PostgreSQL. Se comprobó la entrega del JPEG del volumen, el fallback y el rechazo de acceso a estudiantes y docentes ajenos al proyecto.

### Archivo y revisión asistida del entregable

- `GET /api/v1/projects/{projectId}/deliverables/{deliverableId}/document/{documentId}` descarga el archivo actual con el proveedor local o S3. Requiere docente mentor activo. Responde 404 si el entregable no pertenece al proyecto o el documento ya no corresponde a la revisión actual.
- `POST /api/v1/projects/{projectId}/deliverables/{deliverableId}/document/{documentId}/ai-review` requiere la misma autorización y estado `SUBMITTED`. Extrae texto DOCX o PDF, usa el proveedor de embeddings existente para recuperar fragmentos relevantes por criterio y genera sugerencias en español. Devuelve `data.review` con `summary`, `partial` y `criteria`. Cada criterio contiene `id`, `name`, `weightPercent`, `evidence` y `nextStep`. El análisis no registra notas ni decisiones. Para archivos extensos recupera fragmentos de los primeros 18 000 caracteres. Un documento ilegible o un proveedor no disponible devuelve un error y permite continuar la evaluación manual.
- Revisión verificada con las pruebas de entregables y Playwright. No requiere migración.

Si Google responde con HTTP 429, la revisión devuelve HTTP 429 con `DELIVERABLE_AI_EMBEDDING_LIMIT` o `DELIVERABLE_AI_GENERATION_LIMIT`, según la etapa. Otros fallos conservan su mensaje general y no se presentan como saldo agotado.

### Listado y agenda semanal del docente

- `GET /api/v1/mentors/me/sessions/page` devuelve las sesiones propias con el nombre del proyecto. Admite `q` (nombre o tema, máximo 120 caracteres), `from` inclusivo, `to` exclusivo, `status` (`SCHEDULED`, `TO_CLOSE`, `MISSING_MINUTES`, `DONE`, `CANCELLED` o `ACTION_REQUIRED`), `page` desde cero, `size` de 1 a 50 y `containing` (UUID para un enlace directo). Ordena de lo más reciente a lo más antiguo. La agenda semanal consume el listado por rango. El filtro `ACTION_REQUIRED` permanece disponible en el contrato.
- `GET /api/v1/projects/{projectId}/sessions/{sessionId}/minutes-file` permite al docente autor y mentor activo descargar el adjunto del acta. Devuelve 404 cuando no existe un archivo para la sesión propia. El listado y la lectura requieren autenticación y no requieren migración.

El cierre de una sesión mediante `PATCH /api/v1/projects/{projectId}/sessions/{sessionId}` acepta `attendeeNotes`, `commitments` y la fecha opcional `followUpDate` en formato ISO. El acta completa requiere `DONE`, desarrollo en `minutesText`, asistentes y compromisos. Los acuerdos se guardan en `agreements`. Las respuestas de sesión exponen estos campos y la migración Flyway V50 conserva las actas anteriores. El listado por estado reconoce un acta estructurada como completa sin exigir un archivo. Se verificó la compilación y la suite de gestión de sesiones.

Verificación de la entrega: `./mvnw test` ejecutó 229 pruebas. En PostgreSQL local se verificó Flyway V50, el cierre estructurado, la carga posterior del DOCX y la descarga autenticada con bytes idénticos al archivo original.
