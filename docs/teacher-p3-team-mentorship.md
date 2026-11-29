# Invitación de mentor desde un equipo (P3)

`POST /v1/teams/invitations/{invitationId}/accept` mantiene el contrato existente. Solo el usuario invitado puede aceptar. Si la invitación tiene rol `MENTOR`, el equipo debe tener exactamente un proyecto vinculado y activo. El usuario debe ser un docente activo y no puede ser el creador del proyecto.

La aceptación incorpora al docente como miembro `MENTOR` del equipo y como mentor activo del proyecto dentro de la misma transacción. El mentor anterior se desactiva; las asignaciones administrativas pendientes o aceptadas quedan `SUPERSEDED` para evitar aceptaciones posteriores contradictorias. La operación registra auditoría y evento de cambio del proyecto. Si alguna validación falla, no se confirma la aceptación del equipo.

Una invitación `MEMBER`, `REVIEWER` u otro rol no modifica el mentor del proyecto. Con cero o varios proyectos activos se responde el error de negocio `TEAM_MENTOR_PROJECT_REQUIRED`; se debe dejar un solo vínculo antes de reintentar.
