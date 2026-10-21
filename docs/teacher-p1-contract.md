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
