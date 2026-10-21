# Contrato de mentoría docente P2

Todas las rutas llevan el prefijo global `/api`, requieren JWT y devuelven `{ "success": true, "data": ... }`. Este documento complementa y, donde se indica, sustituye el contrato histórico de P1.

## Invitación y aceptación de mentoría (3.2)

- `PUT /api/v1/projects/{projectId}/mentor` con `{ "mentorId": "UUID" }` requiere `PROJECT_MEMBER_MANAGE` y devuelve `MentorAssignmentResponse`. El usuario debe ser un docente activo y no ser el creador del proyecto. Solo puede haber una invitación pendiente por proyecto. **Cambio respecto a P1:** la operación ya no concede acceso inmediatamente.
- `GET /api/v1/mentors/me/assignments` devuelve únicamente las asignaciones del docente autenticado, ordenadas por fecha descendente. Cada registro contiene `id`, `projectId`, `projectName`, `mentorId`, `assignedBy`, `status`, `assignedAt` y `respondedAt`. Estados: `PENDING`, `ACCEPTED`, `REJECTED`, `SUPERSEDED`.
- `POST /api/v1/projects/{projectId}/mentor/accept` y `POST /api/v1/projects/{projectId}/mentor/reject` solo aceptan al docente invitado. Aceptar crea la membresía `MENTOR` activa y sustituye la mentoría anterior; rechazar no concede acceso. Una invitación respondida no puede responderse de nuevo.
- Las mentorías ya activas antes de P2 no se migran a invitaciones ni pierden acceso. Si se acepta un mentor nuevo, la mentoría anterior queda inactiva.
- La notificación `MENTOR_ASSIGNED` ahora significa *invitación pendiente*: `referenceType=MENTOR_ASSIGNMENT`, `referenceId=projectId`. El frontend debe abrir la lista de asignaciones, no el detalle del proyecto, porque aún no hay acceso hasta aceptar.

Los errores de dominio usan `code` y `message` en español. El cuerpo de la respuesta de `PUT /mentor` cambió de `ProjectResponse` a `MentorAssignmentResponse`; los clientes deben actualizar su tipado.
